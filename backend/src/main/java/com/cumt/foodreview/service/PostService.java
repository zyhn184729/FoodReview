// 声明包名：本类属于业务服务层 service 包
package com.cumt.foodreview.service;

// 导入业务异常类：业务校验失败时抛出该异常，由全局异常处理器统一转换
import com.cumt.foodreview.common.BusinessException;
// 导入分页结果包装类：统一封装分页数据返回给前端
import com.cumt.foodreview.common.PageResult;
// 导入发帖请求 DTO：接收创建帖子时前端提交的参数
import com.cumt.foodreview.dto.PostCreateRequest;
// 导入帖子视图对象 VO：向前端返回帖子数据（含图片列表等展示字段）
import com.cumt.foodreview.dto.PostVO;
// 导入帖子实体类：对应数据库中的帖子表记录
import com.cumt.foodreview.entity.Post;
// 导入评论 Mapper：帖子删除时用于级联删除其下的评论
import com.cumt.foodreview.mapper.CommentMapper;
// 导入商家 Mapper：用于校验帖子关联的商家是否存在
import com.cumt.foodreview.mapper.MerchantMapper;
// 导入帖子 Mapper：负责帖子表的增、删、改、查操作
import com.cumt.foodreview.mapper.PostMapper;
// 导入 WebSocket 通知处理器：新帖发布成功后向在线用户实时广播
import com.cumt.foodreview.websocket.NotifyWebSocketHandler;
// 导入 Jackson 类型引用：用于在反序列化时保留 List<String> 泛型信息
import com.fasterxml.jackson.core.type.TypeReference;
// 导入 Jackson 对象映射器：用于 JSON 字符串与对象之间的序列化/反序列化
import com.fasterxml.jackson.databind.ObjectMapper;
// 导入 PageHelper 分页插件：调用后对紧邻的下一条查询开启数据库物理分页
import com.github.pagehelper.PageHelper;
// 导入 PageInfo 分页信息类：从查询结果中提取总条数、总页数等分页元数据
import com.github.pagehelper.PageInfo;
// 导入 Lombok 构造器注解：为所有 final 字段自动生成构造方法
import lombok.RequiredArgsConstructor;
// 导入 Spring 的 Service 注解：将本类注册为业务层 Spring Bean
import org.springframework.stereotype.Service;
// 导入 Spring 的事务注解：为方法开启声明式事务，保证多条 SQL 的原子性
import org.springframework.transaction.annotation.Transactional;

// 导入 ArrayList：用于构建可变的图片地址列表
import java.util.ArrayList;
// 导入 List 接口：用于声明列表类型
import java.util.List;
// 导入 Set 接口：用于声明不可变的合法排序方式集合
import java.util.Set;

// 标注本类为 Spring 业务层组件，由容器扫描并创建单例 Bean
@Service
// 为所有 final 成员字段生成构造方法，实现构造器方式的依赖注入
@RequiredArgsConstructor
// 定义帖子业务服务类：封装帖子列表、详情、创建、删除及商家关联等核心逻辑
public class PostService {

    // 定义允许的列表排序方式集合：newest 最新、oldest 最早、rating 评分、hot 热门
    private static final Set<String> FEED_SORTS = Set.of("newest", "oldest", "rating", "hot");
    // 定义分页单页条数上限为 50，防止一次查询过多数据影响性能
    private static final int MAX_PAGE_SIZE = 50;

    // 注入帖子 Mapper：负责帖子表的数据访问
    private final PostMapper postMapper;
    // 注入评论 Mapper：删除帖子时同步逻辑删除其下评论
    private final CommentMapper commentMapper;
    // 注入商家 Mapper：创建/更新帖子时校验商家是否存在
    private final MerchantMapper merchantMapper;
    // 注入缓存服务：内容变更后清理缓存，避免前端读到旧数据
    private final CacheService cacheService;
    // 注入 WebSocket 推送处理器：新帖创建后向在线用户广播
    private final NotifyWebSocketHandler webSocketHandler;
    // 注入 Jackson 序列化器：负责图片列表与 JSON 字符串之间的转换
    private final ObjectMapper objectMapper;

    // 查询帖子信息流（分页）：支持按商家、用户、关键词过滤，并指定排序方式
    public PageResult<PostVO> feed(int page, int size, Long sid, Long uid, String keyword, String sort, Boolean featured) {
        // 将页码下限修正为 1，避免传入 0 或负数导致分页异常
        int safePage = Math.max(page, 1);
        // 将每页条数约束在 1 到最大上限之间，避免越界查询
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        // 校验排序参数：不在白名单内时统一回退为按最新排序 newest
        String safeSort = FEED_SORTS.contains(sort) ? sort : "newest";
        // 去除关键词首尾空白；为 null 时保持 null，表示不按关键词过滤
        String safeKeyword = keyword == null ? null : keyword.trim();

        // 开启 PageHelper 物理分页，仅对紧邻的下一条查询语句生效
        PageHelper.startPage(safePage, safeSize);
        // 调用 Mapper 查询信息流列表：参数为商家、用户、关键词、排序；false 表示非后台查询
        List<PostVO> posts = postMapper.selectFeed(sid, uid, safeKeyword, safeSort, false, featured);
        // 用 PageInfo 包装查询结果，提取总条数等分页信息
        PageInfo<PostVO> info = new PageInfo<>(posts);
        // 遍历结果集，把每条帖子的图片 JSON 字符串解析为图片列表
        posts.forEach(this::parseImages);
        // 组装统一的分页结果对象并返回
        return PageResult.of(info, safePage, safeSize);
    } // feed 方法结束

    // 根据帖子主键查询帖子详情
    public PostVO detail(Long pid) {
        // 调用 Mapper 按主键查询帖子视图对象
        PostVO post = postMapper.selectByPid(pid);
        // 判断帖子不存在或已被逻辑删除（deleted 字段等于 1）
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            // 抛出 404 业务异常，提示帖子不存在或已删除
            throw BusinessException.notFound("帖子不存在或已被删除");
        } // 是否存在性判断结束
        // 解析帖子中的图片 JSON 字符串为图片列表
        parseImages(post);
        // 返回解析完成的帖子详情
        return post;
    } // detail 方法结束

    // 创建帖子：开启事务，保证帖子插入与后续查询的一致性
    @Transactional
    public PostVO create(Long uid, PostCreateRequest request) {
        // 若前端传入了商家 id，则先校验该商家是否存在
        if (request.getSid() != null && merchantMapper.findById(request.getSid()) == null) {
            // 商家不存在时抛出业务异常，终止创建流程
            throw new BusinessException("关联的商家不存在");
        } // 商家存在性校验结束
        // 对图片地址列表做清洗与合法性校验，得到规范化后的图片列表
        List<String> images = normalizeImages(request.getImages());
        // 创建帖子实体对象，准备写入数据库
        Post post = new Post();
        // 设置发帖用户 id 为当前登录用户
        post.setUid(uid);
        // 设置关联的商家 id，可为空表示不关联任何商家
        post.setSid(request.getSid());
        // 去除标题首尾空白后设置标题
        post.setTitle(request.getTitle().trim());
        // 去除正文首尾空白后设置正文内容
        post.setContent(request.getContent().trim());
        // 设置帖子评分
        post.setRating(request.getRating());
        // 将图片列表序列化为 JSON 字符串后写入图片字段
        post.setImages(writeImages(images));
        // 设置逻辑删除标记为 0，表示未删除
        post.setDeleted(0);
        // 插入帖子记录，自增主键会回写到实体对象的 pid 字段
        postMapper.insert(post);

        // 按主键重新查询帖子，获得包含昵称、商家名等完整信息的视图对象
        PostVO detail = postMapper.selectByPid(post.getPid());
        // 解析图片 JSON 字符串为图片列表
        parseImages(detail);
        // 清理内容相关缓存，保证后续查询能获取到最新数据
        cacheService.evictContentCaches();
        // 通过 WebSocket 向所有在线用户广播新帖通知
        webSocketHandler.broadcastNewPost(detail);
        // 返回创建成功后的帖子详情
        return detail;
    } // create 方法结束

    // 修改当前用户自己发布的帖子：复用创建请求 DTO，保留原发布时间与精选状态
    @Transactional
    public PostVO updateOwn(Long uid, Long pid, PostCreateRequest request) {
        // 查询帖子实体，用于校验存在性与归属
        Post post = postMapper.findEntityById(pid);
        // 判断帖子不存在或已被逻辑删除
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            throw BusinessException.notFound("帖子不存在或已被删除");
        }
        // 判断当前登录用户是否为帖子的发布者
        if (!post.getUid().equals(uid)) {
            throw BusinessException.forbidden("只能修改自己发布的帖子");
        }
        // 校验新关联的商家是否存在
        if (request.getSid() != null && merchantMapper.findById(request.getSid()) == null) {
            throw new BusinessException("关联的商家不存在");
        }
        // 清洗图片地址列表
        List<String> images = normalizeImages(request.getImages());
        // 构造只包含可编辑字段的实体对象
        Post update = new Post();
        update.setPid(pid);
        update.setUid(uid);
        update.setSid(request.getSid());
        update.setTitle(request.getTitle().trim());
        update.setContent(request.getContent().trim());
        update.setRating(request.getRating());
        update.setImages(writeImages(images));
        // 仅更新属于当前用户且未删除的帖子
        int rows = postMapper.updateOwn(update);
        if (rows == 0) {
            throw BusinessException.forbidden("只能修改自己发布的帖子");
        }
        // 清理内容相关缓存
        cacheService.evictContentCaches();
        // 重新查询帖子详情，返回完整作者、商家与图片信息
        PostVO detail = postMapper.selectByPid(pid);
        parseImages(detail);
        return detail;
    }

    // 删除当前用户自己发布的帖子：开启事务，帖子与评论一起逻辑删除
    @Transactional
    public void deleteOwn(Long uid, Long pid) {
        // 查询帖子实体，用于校验存在性与归属
        Post post = postMapper.findEntityById(pid);
        // 判断帖子不存在或已被逻辑删除
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            // 抛出 404 业务异常，提示帖子不存在或已删除
            throw BusinessException.notFound("帖子不存在或已被删除");
        } // 是否存在性判断结束
        // 判断当前登录用户是否为帖子的发布者
        if (!post.getUid().equals(uid)) {
            // 非作者本人时抛出 403 业务异常，禁止越权删除
            throw BusinessException.forbidden("只能删除自己发布的帖子");
        } // 归属权限判断结束
        // 逻辑删除帖子，附加 uid 条件防止并发下的越权操作
        postMapper.softDeleteOwn(pid, uid);
        // 级联逻辑删除该帖子下的所有评论
        commentMapper.softDeleteByPid(pid);
        // 清理内容相关缓存，使删除结果立即生效
        cacheService.evictContentCaches();
    } // deleteOwn 方法结束

    // 后台管理端分页查询帖子列表：支持按关键词、商家与精选状态过滤
    public PageResult<PostVO> adminList(int page, int size, String keyword, Long sid, Boolean featured) {
        // 将页码下限修正为 1，避免非法页码
        int safePage = Math.max(page, 1);
        // 将每页条数约束在 1 到最大上限之间
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        // 去除关键词首尾空白；为 null 时表示不过滤
        String safeKeyword = keyword == null ? null : keyword.trim();
        // 开启 PageHelper 物理分页，仅对下一条查询生效
        PageHelper.startPage(safePage, safeSize);
        // 调用 Mapper 查询帖子列表：用户参数传 null，按 pid 排序，false 表示非信息流查询
        List<PostVO> posts = postMapper.selectFeed(sid, null, safeKeyword, "pid", false, featured);
        // 用 PageInfo 包装结果，提取分页统计信息
        PageInfo<PostVO> info = new PageInfo<>(posts);
        // 遍历结果集，解析每条帖子的图片列表
        posts.forEach(this::parseImages);
        // 组装统一分页结果并返回
        return PageResult.of(info, safePage, safeSize);
    } // adminList 方法结束

    // 后台管理员删除帖子：开启事务，帖子与评论一起逻辑删除
    @Transactional
    public void adminDelete(Long pid) {
        // 查询帖子实体，用于校验是否存在
        Post post = postMapper.findEntityById(pid);
        // 判断帖子不存在或已被逻辑删除
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            // 抛出 404 业务异常，提示帖子不存在或已删除
            throw BusinessException.notFound("帖子不存在或已被删除");
        } // 是否存在性判断结束
        // 执行逻辑删除帖子（管理员操作，无需校验作者归属）
        postMapper.softDelete(pid);
        // 级联逻辑删除该帖子下的所有评论
        commentMapper.softDeleteByPid(pid);
        // 清理内容相关缓存，使删除结果立即生效
        cacheService.evictContentCaches();
    } // adminDelete 方法结束

    // 后台更新帖子关联的商家：开启事务，保证校验与更新的原子性
    @Transactional
    public PostVO updateMerchant(Long pid, Long sid) {
        // 查询帖子实体，用于校验是否存在
        Post post = postMapper.findEntityById(pid);
        // 判断帖子不存在或已被逻辑删除
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            // 抛出 404 业务异常，提示帖子不存在或已删除
            throw BusinessException.notFound("帖子不存在或已被删除");
        } // 是否存在性判断结束
        // 若指定了新的商家 id，则校验该商家是否存在
        if (sid != null && merchantMapper.findById(sid) == null) {
            // 商家不存在时抛出业务异常，终止更新流程
            throw new BusinessException("商家不存在");
        } // 商家存在性校验结束
        // 更新帖子的关联商家 id
        postMapper.updateMerchant(pid, sid);
        // 清理内容相关缓存，保证关联关系变更及时生效
        cacheService.evictContentCaches();
        // 重新查询帖子，返回包含新商家信息的最新详情
        PostVO detail = postMapper.selectByPid(pid);
        // 解析图片 JSON 字符串为图片列表
        parseImages(detail);
        // 返回更新后的帖子详情
        return detail;
    } // updateMerchant 方法结束

    // 解除帖子与商家的关联：开启事务，保证查询、校验与更新的原子性
    @Transactional
    public PostVO unlinkMerchant(Long pid) {
        // 查询帖子实体，用于校验是否存在
        Post post = postMapper.findEntityById(pid);
        // 判断帖子不存在或已被逻辑删除
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            // 抛出 404 业务异常，提示帖子不存在或已删除
            throw BusinessException.notFound("帖子不存在或已被删除");
        } // 是否存在性判断结束
        // 将帖子的商家关联字段置空，解除关联
        postMapper.unlinkMerchant(pid);
        // 清理内容相关缓存，使解除关联的结果及时生效
        cacheService.evictContentCaches();
        // 重新查询帖子，返回解除关联后的最新详情
        PostVO detail = postMapper.selectByPid(pid);
        // 解析图片 JSON 字符串为图片列表
        parseImages(detail);
        // 返回更新后的帖子详情
        return detail;
    } // unlinkMerchant 方法结束

    // 管理员设置/取消站长精选
    @Transactional
    public PostVO updateFeatured(Long pid, boolean featured) {
        Post post = postMapper.findEntityById(pid);
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            throw BusinessException.notFound("帖子不存在或已被删除");
        }
        postMapper.updateFeatured(pid, featured ? 1 : 0);
        cacheService.evictContentCaches();
        PostVO detail = postMapper.selectByPid(pid);
        parseImages(detail);
        return detail;
    }

    // 公共方法：将帖子 VO 中的图片 JSON 字符串解析为图片列表（供其他服务复用）
    public void parseImages(PostVO post) {
        // 防御性判断：帖子对象为空时直接返回，避免空指针
        if (post == null) {
            // 空对象无需处理，直接结束方法
            return;
        } // 空值判断结束
        // 先初始化空的图片列表作为默认值（图片字段为空或解析失败时使用）
        List<String> images = new ArrayList<>();
        // 判断图片 JSON 字符串非 null 且非空白
        if (post.getImagesJson() != null && !post.getImagesJson().isBlank()) {
            // 尝试解析 JSON 字符串，异常时走兜底逻辑
            try {
                // 使用 Jackson 将 JSON 数组字符串反序列化为 List<String>，TypeReference 保留泛型信息
                images = objectMapper.readValue(post.getImagesJson(), new TypeReference<List<String>>() {
                }); // 匿名子类结束，readValue 调用完成
            // 捕获解析过程中的任何异常（如数据格式不合法）
            } catch (Exception ignored) {
                // 解析失败时重置为空列表，保证接口不因脏数据报错
                images = new ArrayList<>();
            } // try-catch 结束
        } // 图片字段非空判断结束
        // 将解析得到的图片列表设置回 VO，供前端直接使用
        post.setImages(images);
    } // parseImages 方法结束

    // 私有方法：清洗并校验图片地址列表，返回规范化后的列表
    private List<String> normalizeImages(List<String> images) {
        // 入参为空或空列表时，直接返回不可变空列表
        if (images == null || images.isEmpty()) {
            // 返回空列表，表示该帖子没有图片
            return List.of();
        } // 空值判断结束
        // 校验图片数量上限：单帖最多 9 张图片
        if (images.size() > 9) {
            // 超过上限时抛出业务异常，提示用户
            throw new BusinessException("最多上传 9 张图片");
        } // 数量校验结束
        // 创建结果列表，用于存放清洗后的合法图片地址
        List<String> result = new ArrayList<>();
        // 遍历原始图片地址列表，逐个校验
        for (String image : images) {
            // 跳过 null 或空白字符串的图片项
            if (image == null || image.isBlank()) {
                // 直接进入下一次循环
                continue;
            } // 空白项判断结束
            // 去除地址首尾空白，得到规范化的地址值
            String value = image.trim();
            // 校验地址长度：超过 500 字符视为非法
            if (value.length() > 500) {
                // 地址过长时抛出业务异常
                throw new BusinessException("图片地址过长");
            } // 长度校验结束
            // 校验地址前缀：仅允许站内上传目录或内置图片目录
            if (!(value.startsWith("/uploads/") || value.startsWith("/images/")
                    // 或者合法的 http/https 远程图片地址
                    || value.startsWith("https://") || value.startsWith("http://"))) {
                // 不满足任一合法前缀时抛出业务异常
                throw new BusinessException("图片地址不合法");
            } // 地址合法性校验结束
            // 将合法的图片地址加入结果列表
            result.add(value);
        } // for 循环结束
        // 返回清洗后的图片地址列表
        return result;
    } // normalizeImages 方法结束

    // 私有方法：将图片地址列表序列化为 JSON 字符串，用于存入数据库
    private String writeImages(List<String> images) {
        // 尝试执行 JSON 序列化，异常时转换为业务异常
        try {
            // 使用 Jackson 将 List<String> 序列化为 JSON 数组字符串
            return objectMapper.writeValueAsString(images);
        // 捕获序列化异常
        } catch (Exception ex) {
            // 序列化失败时抛出业务异常，提示图片信息处理失败
            throw new BusinessException("图片信息处理失败");
        } // try-catch 结束
    } // writeImages 方法结束
} // PostService 类结束
