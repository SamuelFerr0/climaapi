package com.example.ClimaAPI.service;
import com.example.ClimaAPI.objetos.ClimaAtual;
import com.example.ClimaAPI.objetos.PrevisaoCidade;
import com.example.ClimaAPI.objetos.PrevisaoDia;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ClimaService {

    @Value("${openweather.api.key}")
    private String chaveApi;

    @Value("${openweather.url.clima}")
    private String urlClimaAtual;

    @Value("${openweather.url.previsao}")
    private String urlPrevisao;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ClimaAtual consultarClimaAtual(String cidade) throws Exception {
        String url = urlClimaAtual + "?q=" + cidade + "&appid=" + chaveApi + "&units=metric&lang=pt_br";

        try {
            String json = buscarJson(url);
            return converterClimaAtual(json);
        } catch (Exception e) {
            throw new Exception("Não foi possível obter o clima de '" + cidade + "': " + e.getMessage());
        }
    }

    public PrevisaoCidade consultarPrevisao(String cidade) throws Exception {
        String url = urlPrevisao + "?q=" + cidade + "&appid=" + chaveApi + "&units=metric&lang=pt_br";

        try {
            String json = buscarJson(url);
            return converterPrevisao(json);
        } catch (Exception e) {
            throw new Exception("Não foi possível obter a previsão de '" + cidade + "': " + e.getMessage());
        }
    }

    private String buscarJson(String url) throws Exception {
        try {
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            throw new Exception("erro ao consultar a API externa.");
        }
    }

    private ClimaAtual converterClimaAtual(String json) throws Exception {
        try {
            JsonNode raiz = objectMapper.readTree(json);

            ClimaAtual resposta = new ClimaAtual();
            resposta.setCidade(raiz.get("name").asString());
            resposta.setPais(raiz.get("sys").get("country").asString());

            JsonNode principal = raiz.get("main");
            resposta.setTemperatura(principal.get("temp").asDouble());
            resposta.setSensacaoTermica(principal.get("feels_like").asDouble());
            resposta.setTemperaturaMinima(principal.get("temp_min").asDouble());
            resposta.setTemperaturaMaxima(principal.get("temp_max").asDouble());
            resposta.setUmidade(principal.get("humidity").asInt());

            JsonNode vento = raiz.get("wind");
            resposta.setVelocidadeVento(vento.get("speed").asDouble());
            if (vento.has("deg")) {
                resposta.setDirecaoVento(vento.get("deg").asInt());
            }

            JsonNode tempoAtual = raiz.get("weather").get(0);
            resposta.setCondicao(tempoAtual.get("main").asString());
            resposta.setDescricaoCondicao(tempoAtual.get("description").asString());

            long timestamp = raiz.get("dt").asLong();
            resposta.setDataHoraConsulta(formatarDataHora(timestamp));

            return resposta;
        } catch (Exception e) {
            throw new Exception("falha ao processar os dados de clima.");
        }
    }

    private PrevisaoCidade converterPrevisao(String json) throws Exception {
        try {
            JsonNode raiz = objectMapper.readTree(json);

            PrevisaoCidade previsaoCidade = new PrevisaoCidade();

            JsonNode cidadeJson = raiz.get("city");
            previsaoCidade.setCidade(cidadeJson.get("name").asString());
            previsaoCidade.setPais(cidadeJson.get("country").asString());

            List<PrevisaoDia> previsoes = new ArrayList<>();
            for (JsonNode item : raiz.get("list")) {
                PrevisaoDia previsaoDia = new PrevisaoDia();
                previsaoDia.setDataHora(item.get("dt_txt").asString());

                JsonNode principal = item.get("main");
                previsaoDia.setTemperatura(principal.get("temp").asDouble());
                previsaoDia.setTemperaturaMinima(principal.get("temp_min").asDouble());
                previsaoDia.setTemperaturaMaxima(principal.get("temp_max").asDouble());
                previsaoDia.setUmidade(principal.get("humidity").asInt());

                JsonNode tempoAtual = item.get("weather").get(0);
                previsaoDia.setCondicao(tempoAtual.get("main").asString());
                previsaoDia.setDescricaoCondicao(tempoAtual.get("description").asString());

                previsoes.add(previsaoDia);
            }

            previsaoCidade.setPrevisoes(previsoes);
            return previsaoCidade;
        } catch (Exception e) {
            throw new Exception("falha ao processar os dados de previsão.");
        }
    }

    private String formatarDataHora(long timestamp) {
        return Instant.ofEpochSecond(timestamp)
                .atZone(ZoneId.of("America/Sao_Paulo"))
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
}
