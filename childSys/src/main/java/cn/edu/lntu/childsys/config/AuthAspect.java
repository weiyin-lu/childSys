package cn.edu.lntu.childsys.config;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.UserContext;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限校验切面
 */
@Aspect
@Component
public class AuthAspect {

    @Around("@within(cn.edu.lntu.childsys.common.RequireLogin) || @annotation(cn.edu.lntu.childsys.common.RequireLogin)")
    public Object checkLogin(ProceedingJoinPoint joinPoint) throws Throwable {
        if (UserContext.get() == null) {
            sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录或登录已过期");
            return null;
        }
        return joinPoint.proceed();
    }

    @Around("@within(cn.edu.lntu.childsys.common.RequireRole) || @annotation(cn.edu.lntu.childsys.common.RequireRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint) throws Throwable {
        if (UserContext.get() == null) {
            sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录或登录已过期");
            return null;
        }

        RequireRole requireRole = getAnnotation(joinPoint, RequireRole.class);
        if (requireRole != null) {
            String[] roles = requireRole.value();
            String currentRole = UserContext.getCurrentRole();
            
            if (currentRole == null || !Arrays.asList(roles).contains(currentRole)) {
                sendError(HttpServletResponse.SC_FORBIDDEN, "无权限访问");
                return null;
            }
        }
        
        return joinPoint.proceed();
    }

    private void sendError(int status, String message) throws Exception {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if (response != null) {
                response.setStatus(status);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + message + "\"}");
            }
        }
    }

    private <T extends java.lang.annotation.Annotation> T getAnnotation(ProceedingJoinPoint joinPoint, Class<T> annotationClass) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        T annotation = method.getAnnotation(annotationClass);
        if (annotation == null) {
            annotation = joinPoint.getTarget().getClass().getAnnotation(annotationClass);
        }
        return annotation;
    }
}
