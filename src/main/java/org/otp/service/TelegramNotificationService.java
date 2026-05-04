package org.otp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.otp.dao.UserDao;
import org.otp.exception.DeliveryOtpCodeException;
import org.otp.model.OtpCode;
import org.otp.model.User;
import org.otp.util.ConfigUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Slf4j
@Service
public class TelegramNotificationService {

    private String telegramApi;
    private String token;
    private String botName;
    @Autowired
    private UserDao userDao;


    public TelegramNotificationService() {
        log.debug("Инициализация TelegramNotificationService");
        Properties config = ConfigUtils.loadConfig("telegram.properties");
        this.telegramApi = config.getProperty("telegram.api");
        this.token = config.getProperty("bot.token");
        this.botName = config.getProperty("bot.name");
        log.info("Telegram бот инициализирован, token: {}", token);
    }


    public void sendCode(User user, OtpCode code) {
        log.info("Отправка Telegram сообщения для {}", user.getTelegram());
        if (user.getTelegramChatId() == null) {
            getChatId(user);
        }

        String message = String.format("%s, your confirmation code is: %s", user.getTelegram(), code.getCode());

        String url = String.format("%s%s/sendMessage?chat_id=%s&text=%s",
                this.telegramApi,
                this.token,
                user.getTelegramChatId(),
                urlEncode(message));

        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        HttpClient httpClient = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            if (statusCode != 200) {
                log.warn("Telegram API ошибка. Status code: {}, Response: {}", statusCode, response.body());
                throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось отправть OTP код в Telegram");
            } else {
                log.debug("Telegram ответ: {}", response.body());
            }
        }
        catch (InterruptedException e) {
            log.warn("Ошибка отправки Telegram сообщения: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось отправть OTP код в Telegram");
        }
        catch (IOException e) {
            log.warn("Ошибка отправки Telegram сообщения: {}", e.getMessage(), e);
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось отправть OTP код в Telegram");
        }
    }

    private void getChatId(User user) {
        String url = String.format("%s%s/getUpdates",
                telegramApi,
                token);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            log.debug("Telegram ответ: {}", response.body());
            if (statusCode != 200) {
                log.warn("Telegram API ошибка. Status code: {}, Response: {}", statusCode, response.body());
                throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось получить Telegram ChatId");
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());
            JsonNode updates = root.get("result");
            String userName = user.getTelegram();
            for (JsonNode update : updates) {
                JsonNode message = update.get("message");
                if (message != null && message.has("from")) {
                    JsonNode userChat = message.get("from");
                    if (userChat.has("username") && userName.equalsIgnoreCase(userChat.get("username").asText())) {
                        String userId = userChat.get("id").asText();
                        log.debug("Найден id для {}: chatid={}", userName, userId);
                        userDao.updateTelegramChatId(user.getId(), userId);
                        user.setTelegramChatId(userId);
                        User freshUser = userDao.findUserById(user.getId());
                        log.info("Свежий пользователь из БД: telegramChatId = {}", freshUser.getTelegramChatId());
                        return;
                    }
                }
            }
            throw new DeliveryOtpCodeException.ErrorSendOtpCode(
                    "Чат пользователя не найден для Telegram. Начните чат с ботом " + botName + " и повторите запрос кода");
        }
        catch (IOException e) {
            log.warn("Ошибка поиска chatid Telegram сообщения: {}", e.getMessage(), e);
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось отправть OTP код в Telegram");
        }
        catch (InterruptedException e) {
            log.warn("Ошибка поиска chatid Telegram сообщения: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось отправть OTP код в Telegram");
        }
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

}
