package ru.skypro.homework.filter;


import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class BasicAuthCorsFilter extends OncePerRequestFilter {
    /**
     * Внутренняя реализация фильтрации HTTP-запросов.
     * <p>
     * Метод добавляет заголовок {@code Access-Control-Allow-Credentials: true} к ответу сервера,
     * позволяя браузеру передавать учетные данные (credentials) при кросс-доменных запросах.
     * После установки заголовка управление передается следующему фильтру в цепочке или целевому обработчику.
     * </p>
     *
     * @param httpServletRequest  объект запроса, содержащий данные о входящем HTTP-запросе
     * @param httpServletResponse объект ответа, используемый для формирования HTTP-ответа клиенту
     * @param filterChain         цепочка фильтров, позволяющая передать управление следующему элементу цепи
     * @throws ServletException если произошла ошибка обработки сервлета
     * @throws IOException      если произошла ошибка ввода-вывода при работе с потоком ответа
     */
    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest,
                                    HttpServletResponse httpServletResponse,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        httpServletResponse.addHeader("Access-Control-Allow-Credentials", "true");
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }
}
