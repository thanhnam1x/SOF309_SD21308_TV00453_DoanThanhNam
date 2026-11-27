package com.apolloclinic.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * Đặt mã hóa UTF-8 cho mọi request/response để tiếng Việt hiển thị và lưu đúng.
 * Phải là filter ĐẦU TIÊN trong web.xml (trước khi bất kỳ ai đọc request parameter).
 *
 * <p>Không đặt Content-Type cố định ở đây, vì response có thể là HTML, JSON, CSS, ảnh...
 * Servlet/JSP tự đặt Content-Type phù hợp.</p>
 */
public class EncodingFilter implements Filter {

    private static final String DEFAULT_ENCODING = "UTF-8";

    private String encoding = DEFAULT_ENCODING;

    @Override
    public void init(FilterConfig filterConfig) {
        String configured = filterConfig.getInitParameter("encoding");
        if (configured != null && !configured.isBlank()) {
            encoding = configured.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding(encoding);
        }
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
