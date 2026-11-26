package com.cumt.foodreview.service;

import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.dto.MerchantSaveRequest;
import com.cumt.foodreview.dto.MerchantVO;
import com.cumt.foodreview.entity.Merchant;
import com.cumt.foodreview.mapper.MerchantMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private static final Set<String> SORTS = Set.of("sid", "rating", "name");
    private static final int MAX_PAGE_SIZE = 50;

    private final MerchantMapper merchantMapper;
    private final CacheService cacheService;

    @Cacheable(cacheNames = CacheService.MERCHANT_LIST,
            key = "T(java.util.Objects).toString(#keyword, '') + ':' + #sort + ':' + #page + ':' + #size")
    public PageResult<MerchantVO> list(int page, int size, String keyword, String sort) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String safeSort = SORTS.contains(sort) ? sort : "sid";
        String safeKeyword = keyword == null ? null : keyword.trim();

        PageHelper.startPage(safePage, safeSize);
        List<MerchantVO> list = merchantMapper.selectList(safeKeyword, safeSort);
        PageInfo<MerchantVO> info = new PageInfo<>(list);
        return PageResult.of(info, safePage, safeSize);
    }

    @Cacheable(cacheNames = CacheService.MERCHANT_DETAIL, key = "#sid")
    public MerchantVO detail(Long sid) {
        MerchantVO merchant = merchantMapper.selectVOById(sid);
        if (merchant == null) {
            throw BusinessException.notFound("商家不存在");
        }
        return merchant;
    }

    @Cacheable(cacheNames = CacheService.MERCHANT_OPTIONS, key = "T(java.util.Objects).toString(#keyword, '')")
    public List<MerchantVO> options(String keyword) {
        return merchantMapper.selectOptions(keyword == null ? null : keyword.trim(), 30);
    }

    public List<MerchantVO> topRated(int limit) {
        return merchantMapper.selectTopRated(Math.min(Math.max(limit, 1), 10));
    }

    @Transactional
    public MerchantVO create(MerchantSaveRequest request) {
        String name = request.getName().trim();
        if (merchantMapper.countByName(name, null) > 0) {
            throw new BusinessException("已存在同名商家");
        }
        Merchant merchant = new Merchant();
        merchant.setName(name);
        merchant.setImage(blankToNull(request.getImage()));
        merchant.setDescription(blankToNull(request.getDescription()));
        merchant.setCategory(blankToNull(request.getCategory()));
        merchantMapper.insert(merchant);
        cacheService.evictContentCaches();
        return merchantMapper.selectVOById(merchant.getSid());
    }

    @Transactional
    public MerchantVO update(Long sid, MerchantSaveRequest request) {
        Merchant existing = merchantMapper.findById(sid);
        if (existing == null) {
            throw BusinessException.notFound("商家不存在");
        }
        String name = request.getName().trim();
        if (merchantMapper.countByName(name, sid) > 0) {
            throw new BusinessException("已存在同名商家");
        }
        existing.setName(name);
        existing.setImage(blankToNull(request.getImage()));
        existing.setDescription(blankToNull(request.getDescription()));
        existing.setCategory(blankToNull(request.getCategory()));
        merchantMapper.update(existing);
        cacheService.evictContentCaches();
        return merchantMapper.selectVOById(sid);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
