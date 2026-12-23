package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;

public abstract class AppError extends RuntimeException {
    final private String code;
    final private String name;

    AppError(String message, String code) {
        super(message);
        this.code = code;
        this.name = this.getClass().getSimpleName();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "[" + this.getCode() + "]" + this.getMessage();
    }

    public String toJString() {
        Gson gson = new Gson();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", this.getName());
        payload.put("code", this.getCode());
        payload.put("message", this.getMessage());
        return gson.toJson(payload);
    }
}
