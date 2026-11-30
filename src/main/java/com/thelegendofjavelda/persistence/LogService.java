package com.thelegendofjavelda.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service 
public class LogService {
    private static final List<String> logs = new ArrayList<>();

    public static void adicionarLog(String log) {
        logs.add(log);
    }

    public static List<String> listarLogs() {
        return new ArrayList<>(logs);
    }

    public static void limparLogs() {
        logs.clear();
    }

    public static void logOK(String mensagem) {
        adicionarLog("[OK] " + mensagem + " em " + java.time.LocalDateTime.now());
        System.out.println("[OK] " + mensagem + " em " + java.time.LocalDateTime.now());
    }

    public static void logErro(String mensagem) {
        adicionarLog("[ERRO] " + mensagem + " em " + java.time.LocalDateTime.now());
        System.err.println("[ERRO] " + mensagem + " em " + java.time.LocalDateTime.now());
    }

}
