package com.cumt.foodreview.service;

import com.cumt.foodreview.dto.AdminCommentVO;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.dto.UserVO;
import com.cumt.foodreview.mapper.CommentMapper;
import com.cumt.foodreview.mapper.PostMapper;
import com.cumt.foodreview.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelExportService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;

    public byte[] exportUsers(String keyword) {
        List<UserVO> users = userMapper.selectAllForExport(keyword == null ? null : keyword.trim());
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("用户列表");
            CellStyle header = headerStyle(workbook);
            String[] titles = {"UID", "用户名", "昵称", "账号状态", "帖子数", "评论数", "注册时间"};
            createHeader(sheet, header, titles);
            int rowIndex = 1;
            for (UserVO user : users) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(user.getUid());
                row.createCell(1).setCellValue(user.getUsername());
                row.createCell(2).setCellValue(user.getNickname());
                row.createCell(3).setCellValue("ANONYMIZED".equals(user.getStatus()) ? "已匿名" : "正常");
                row.createCell(4).setCellValue(user.getPostCount() == null ? 0 : user.getPostCount());
                row.createCell(5).setCellValue(user.getCommentCount() == null ? 0 : user.getCommentCount());
                row.createCell(6).setCellValue(user.getCreatedAt() == null ? "" : user.getCreatedAt().format(TIME));
            }
            widen(sheet, titles.length);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("导出用户数据失败", ex);
        }
    }

    public byte[] exportPosts(String keyword) {
        List<PostVO> posts = postMapper.selectAllForExport(keyword == null ? null : keyword.trim());
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("帖子列表");
            CellStyle header = headerStyle(workbook);
            String[] titles = {"PID", "标题", "作者", "关联商家", "星级", "评论数", "发布时间", "正文"};
            createHeader(sheet, header, titles);
            int rowIndex = 1;
            for (PostVO post : posts) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(post.getPid());
                row.createCell(1).setCellValue(post.getTitle());
                row.createCell(2).setCellValue(post.getAuthorName());
                row.createCell(3).setCellValue(post.getMerchantName() == null ? "未关联" : post.getMerchantName());
                row.createCell(4).setCellValue(post.getRating());
                row.createCell(5).setCellValue(post.getCommentCount() == null ? 0 : post.getCommentCount());
                row.createCell(6).setCellValue(post.getCreatedAt() == null ? "" : post.getCreatedAt().format(TIME));
                String content = post.getContent() == null ? "" : post.getContent();
                row.createCell(7).setCellValue(content.length() > 1000 ? content.substring(0, 1000) + "…" : content);
            }
            widen(sheet, titles.length);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("导出帖子数据失败", ex);
        }
    }

    public byte[] exportComments(String keyword, Long pid) {
        String safeKeyword = keyword == null ? null : keyword.trim();
        Long safePid = pid != null && pid > 0 ? pid : null;
        List<AdminCommentVO> comments = commentMapper.selectAllForExport(safeKeyword, safePid);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("评论列表");
            CellStyle header = headerStyle(workbook);
            String[] titles = {"CID", "评论内容", "作者", "作者UID", "帖子PID", "所属帖子", "评论时间"};
            createHeader(sheet, header, titles);
            int rowIndex = 1;
            for (AdminCommentVO comment : comments) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(comment.getCid());
                row.createCell(1).setCellValue(comment.getContent());
                row.createCell(2).setCellValue(comment.getAuthorName());
                row.createCell(3).setCellValue(comment.getUid());
                row.createCell(4).setCellValue(comment.getPid());
                row.createCell(5).setCellValue(comment.getPostTitle());
                row.createCell(6).setCellValue(comment.getCreatedAt() == null
                        ? "" : comment.getCreatedAt().format(TIME));
            }
            widen(sheet, titles.length);
            sheet.setColumnWidth(1, 45 * 256);
            sheet.setColumnWidth(5, 32 * 256);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("导出评论数据失败", ex);
        }
    }

    private CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_RED.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private void createHeader(Sheet sheet, CellStyle style, String[] titles) {
        Row row = sheet.createRow(0);
        row.setHeightInPoints(24);
        for (int i = 0; i < titles.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(titles[i]);
            cell.setCellStyle(style);
        }
    }

    private void widen(Sheet sheet, int columns) {
        for (int i = 0; i < columns; i++) {
            sheet.setColumnWidth(i, 20 * 256);
        }
    }
}
