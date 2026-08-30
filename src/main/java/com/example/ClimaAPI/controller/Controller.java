package com.example.ClimaAPI.controller;

import com.example.ClimaAPI.objetos.ClimaAtual;
import com.example.ClimaAPI.objetos.PrevisaoCidade;
import com.example.ClimaAPI.service.ClimaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    private final ClimaService servico;

    public Controller(ClimaService servico) {
        this.servico = servico;
    }

    @GetMapping("/clima")
    public ResponseEntity<?> consultarClimaBeloHorizonte() {
        try {
            ClimaAtual resposta = servico.consultarClimaAtual("Belo Horizonte,BR");
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao consultar o clima: " + e.getMessage());
        }
    }

    @GetMapping("/clima/{cidade}")
    public ResponseEntity<?> consultarClimaCidade(@PathVariable String cidade) {
        try {
            ClimaAtual resposta = servico.consultarClimaAtual(cidade);
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Erro ao consultar o clima: " + e.getMessage());
        }
    }

    @GetMapping("/clima/previsao/{cidade}")
    public ResponseEntity<?> consultarPrevisaoCidade(@PathVariable String cidade) {
        try {
            PrevisaoCidade resposta = servico.consultarPrevisao(cidade);
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Erro ao consultar a previsão: " + e.getMessage());
        }
    }
}
