package com.ruoyi.web.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.web.domain.H5StudentLoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class H5StudentTokenService
{
    private static final String H5_STUDENT_KEY = "h5_student_key";

    private static final String STUDENT_ID = "studentId";

    private static final String TOKEN_KEY_PREFIX = "h5_student_tokens:";

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    @Value("${token.header}")
    private String header;

    @Value("${token.secret}")
    private String secret;

    @Value("${token.expireTime}")
    private int expireTime;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private IAdmStudentService admStudentService;

    public String createToken(AdmStudent student)
    {
        String token = IdUtils.fastUUID();
        H5StudentLoginUser loginUser = new H5StudentLoginUser();
        loginUser.setStudentId(student.getStudentId());
        loginUser.setPhone(student.getPhone());
        loginUser.setToken(token);
        refreshToken(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(H5_STUDENT_KEY, token);
        claims.put(STUDENT_ID, student.getStudentId());
        return createToken(claims);
    }

    public H5StudentLoginUser getLoginUser(HttpServletRequest request)
    {
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token))
        {
            try
            {
                Claims claims = parseToken(token);
                String uuid = (String) claims.get(H5_STUDENT_KEY);
                if (StringUtils.isEmpty(uuid))
                {
                    return null;
                }
                H5StudentLoginUser loginUser = redisCache.getCacheObject(getTokenKey(uuid));
                if (loginUser != null)
                {
                    refreshToken(loginUser);
                }
                return loginUser;
            }
            catch (Exception e)
            {
                return null;
            }
        }
        return null;
    }

    public Long requireStudentId(HttpServletRequest request)
    {
        H5StudentLoginUser loginUser = getLoginUser(request);
        if (loginUser == null || loginUser.getStudentId() == null)
        {
            throwUnauthorized();
        }
        AdmStudent student = admStudentService.selectAdmStudentByStudentId(loginUser.getStudentId());
        if (student == null || "1".equals(student.getLoginStatus()) || "9".equals(student.getStudentStatus())
                || isPasswordChangedAfterLogin(student, loginUser))
        {
            throwUnauthorized();
        }
        return loginUser.getStudentId();
    }

    public void logout(HttpServletRequest request)
    {
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token))
        {
            try
            {
                Claims claims = parseToken(token);
                String uuid = (String) claims.get(H5_STUDENT_KEY);
                if (StringUtils.isNotEmpty(uuid))
                {
                    redisCache.deleteObject(getTokenKey(uuid));
                }
            }
            catch (Exception e)
            {
                return;
            }
        }
    }

    private void refreshToken(H5StudentLoginUser loginUser)
    {
        long now = System.currentTimeMillis();
        if (loginUser.getLoginTime() == null)
        {
            loginUser.setLoginTime(now);
        }
        loginUser.setExpireTime(now + expireTime * MILLIS_MINUTE);
        redisCache.setCacheObject(getTokenKey(loginUser.getToken()), loginUser, expireTime, TimeUnit.MINUTES);
    }

    private boolean isPasswordChangedAfterLogin(AdmStudent student, H5StudentLoginUser loginUser)
    {
        return student.getPwdUpdateTime() != null && loginUser.getLoginTime() != null
                && student.getPwdUpdateTime().getTime() > loginUser.getLoginTime();
    }

    private void throwUnauthorized()
    {
        throw new ServiceException("\u5b66\u751f\u767b\u5f55\u5df2\u8fc7\u671f\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55", HttpStatus.UNAUTHORIZED);
    }

    private String createToken(Map<String, Object> claims)
    {
        return Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    private Claims parseToken(String token)
    {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    private String getToken(HttpServletRequest request)
    {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX))
        {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid)
    {
        return TOKEN_KEY_PREFIX + uuid;
    }
}
