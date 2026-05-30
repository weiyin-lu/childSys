package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.SignInSheetDTO;
import cn.edu.lntu.childsys.entity.*;
import cn.edu.lntu.childsys.mapper.*;
import cn.edu.lntu.childsys.service.SignInSheetService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

@Service
public class SignInSheetServiceImpl implements SignInSheetService {

    @Autowired
    private CourseScheduleMapper scheduleMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CourseBookingMapper bookingMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private ParentMapper parentMapper;

    @Override
    public SignInSheetDTO getSignInSheetData(Long scheduleId) {
        CourseSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排课不存在");
        }
        
        SignInSheetDTO dto = new SignInSheetDTO();
        dto.setScheduleId(scheduleId);
        dto.setClassDate(schedule.getClassDate());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setClassroom(schedule.getClassroom());
        
        // 获取课程信息
        Course course = courseMapper.selectById(schedule.getCourseId());
        if (course != null) {
            dto.setCourseName(course.getName());
        }
        
        // 获取教练信息
        dto.setCoachName(schedule.getCoachName());
        
        // 获取预约学员列表
        List<CourseBooking> bookings = bookingMapper.selectByScheduleId(scheduleId);
        List<SignInSheetDTO.SignInMemberDTO> members = new ArrayList<>();
        
        for (CourseBooking booking : bookings) {
            Member member = memberMapper.selectById(booking.getMemberId());
            if (member != null) {
                SignInSheetDTO.SignInMemberDTO memberDTO = new SignInSheetDTO.SignInMemberDTO();
                memberDTO.setBookingId(booking.getId());
                memberDTO.setMemberId(member.getId());
                memberDTO.setMemberName(member.getName());
                memberDTO.setMemberNo(member.getMemberNo());
                memberDTO.setStatus(booking.getStatus());
                
                // 获取家长电话
                List<Parent> parents = parentMapper.selectByMemberId(member.getId());
                if (!parents.isEmpty()) {
                    memberDTO.setParentPhone(parents.get(0).getPhone());
                }
                
                members.add(memberDTO);
            }
        }
        dto.setMembers(members);
        
        return dto;
    }

    @Override
    public byte[] generateSignInSheetPdf(Long scheduleId) {
        SignInSheetDTO data = getSignInSheetData(scheduleId);
        
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            
            // 加载中文字体（优先使用系统字体）
            PDType0Font font = loadChineseFont(document);
            
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 750;
                float margin = 50;
                
                // 标题
                content.beginText();
                content.setFont(font, 18);
                content.newLineAtOffset(margin + 150, y);
                content.showText("课程签到表");
                content.endText();
                y -= 40;
                
                // 课程信息
                content.setFont(font, 12);
                content.beginText();
                content.newLineAtOffset(margin, y);
                content.showText(String.format("课程名称：%s", data.getCourseName()));
                content.endText();
                y -= 25;
                
                content.beginText();
                content.newLineAtOffset(margin, y);
                content.showText(String.format("上课日期：%s    时间：%s - %s", 
                    data.getClassDate(), data.getStartTime(), data.getEndTime()));
                content.endText();
                y -= 25;
                
                content.beginText();
                content.newLineAtOffset(margin, y);
                content.showText(String.format("教室：%s    教练：%s", 
                    data.getClassroom(), data.getCoachName()));
                content.endText();
                y -= 40;
                
                // 表头
                content.beginText();
                content.newLineAtOffset(margin, y);
                content.showText("序号    会员编号      姓名          家长电话        签到状态    签名");
                content.endText();
                y -= 20;
                
                // 分隔线
                content.moveTo(margin, y);
                content.lineTo(page.getMediaBox().getWidth() - margin, y);
                content.stroke();
                y -= 5;
                
                // 学员列表
                int index = 1;
                for (SignInSheetDTO.SignInMemberDTO member : data.getMembers()) {
                    content.beginText();
                    content.newLineAtOffset(margin, y);
                    String statusText = member.getStatus() == 1 ? "已签到" : 
                                       member.getStatus() == 2 ? "请假" :
                                       member.getStatus() == 3 ? "缺席" : "未签到";
                    content.showText(String.format(" %d      %s        %s    %s      %s", 
                        index++, member.getMemberNo(), member.getMemberName(), 
                        member.getParentPhone() != null ? member.getParentPhone() : "-", statusText));
                    content.endText();
                    y -= 25;
                    
                    if (y < 100) {
                        // 换页
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        y = 750;
                    }
                }
            }
            
            document.save(baos);
            return baos.toByteArray();
            
        } catch (Exception e) {
            throw new RuntimeException("生成PDF失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 加载中文字体
     */
    private PDType0Font loadChineseFont(PDDocument document) {
        // Windows系统字体路径
        String[] fontPaths = {
            "C:/Windows/Fonts/simsun.ttc",      // 宋体
            "C:/Windows/Fonts/msyh.ttc",        // 微软雅黑
            "C:/Windows/Fonts/simhei.ttf",      // 黑体
            "/System/Library/Fonts/PingFang.ttc", // macOS
            "/usr/share/fonts/truetype/droid/DroidSansFallbackFull.ttf" // Linux
        };
        
        for (String path : fontPaths) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                try {
                    return PDType0Font.load(document, fontFile);
                } catch (Exception e) {
                    // 继续尝试下一个字体
                }
            }
        }
        
        // 尝试从classpath加载
        try (InputStream is = getClass().getResourceAsStream("/fonts/NotoSansSC-Regular.otf")) {
            if (is != null) {
                return PDType0Font.load(document, is);
            }
        } catch (Exception e) {
            // 忽略
        }
        
        throw new RuntimeException("未找到中文字体，请安装宋体或微软雅黑字体");
    }
}
