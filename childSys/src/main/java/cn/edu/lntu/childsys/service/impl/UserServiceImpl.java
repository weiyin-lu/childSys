package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.DashboardDTO;
import cn.edu.lntu.childsys.dto.UserDTO;
import cn.edu.lntu.childsys.dto.UserQueryDTO;
import cn.edu.lntu.childsys.entity.User;
import cn.edu.lntu.childsys.mapper.*;
import cn.edu.lntu.childsys.service.UserService;
import cn.edu.lntu.childsys.common.UserContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private CourseScheduleMapper scheduleMapper;
    
    @Autowired
    private CourseBookingMapper bookingMapper;
    
    @Autowired
    private MaterialMapper materialMapper;
    
    @Autowired
    private MaterialRepairMapper repairMapper;
    
    @Autowired
    private CourseHourMapper courseHourMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserDTO add(UserDTO dto) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(dto.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        }
        user.setStatus(1);
        userMapper.insert(user);
        
        return convertToDTO(user);
    }

    @Override
    public UserDTO update(UserDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        
        userMapper.updateById(user);
        return convertToDTO(user);
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public UserDTO getById(Long id) {
        User user = userMapper.selectById(id);
        return user != null ? convertToDTO(user) : null;
    }

    @Override
    public List<UserDTO> listAll() {
        List<User> list = userMapper.selectList(null);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public UserDTO getCurrentUser() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return null;
        }
        return getById(userId);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public DashboardDTO getDashboard() {
        DashboardDTO dto = new DashboardDTO();
        
        // 会员统计
        dto.setTotalMembers(memberMapper.selectCount(null));
        dto.setFormalMembers(memberMapper.countByStatus(2)); // 正式会员
        dto.setTrialMembers(memberMapper.countByStatus(1)); // 体验会员
        
        // 今日课程
        dto.setTodayCourses(scheduleMapper.countByDate(LocalDate.now()));
        
        // 今日预约
        dto.setTodayBookings(bookingMapper.countByDate(LocalDate.now().toString()));
        
        // 库存预警
        dto.setStockWarning((long) materialMapper.selectWarningStock().size());
        
        // 课时预警（剩余课时 <= 5 的正式会员）
        dto.setHourWarning((long) memberMapper.selectLowHoursMembers(5).size());
        
        // 待处理维修
        dto.setPendingRepairs(repairMapper.countPending());
        
        // 本月收入
        dto.setMonthIncome(courseHourMapper.sumMonthIncome(LocalDate.now().getYear(), LocalDate.now().getMonthValue()));
        
        return dto;
    }
    
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        dto.setPassword(null); // 不返回密码
        return dto;
    }

    @Override
    public PageResult<UserDTO> pageQuery(UserQueryDTO query) {
        Page<User> page = new Page<>(query.getCurrent(), query.getSize());

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 用户名模糊查询
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(User::getUsername, query.getUsername());
        }

        // 真实姓名模糊查询
        if (StringUtils.hasText(query.getRealName())) {
            wrapper.like(User::getRealName, query.getRealName());
        }

        // 角色精确筛选
        if (StringUtils.hasText(query.getRole())) {
            wrapper.eq(User::getRole, query.getRole());
        }

        // 状态精确筛选
        if (query.getStatus() != null) {
            wrapper.eq(User::getStatus, query.getStatus());
        }

        // 排序
        if (StringUtils.hasText(query.getOrderBy())) {
            if ("createTime".equals(query.getOrderBy())) {
                wrapper.orderBy(true, query.getAsc() != null && query.getAsc(), User::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(User::getCreateTime);
        }

        userMapper.selectPage(page, wrapper);

        List<UserDTO> records = page.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }
    
    @Override
    public List<UserDTO> listCoaches() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getRole, "COACH")
                .eq(User::getStatus, 1);
        List<User> list = userMapper.selectList(wrapper);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
}
