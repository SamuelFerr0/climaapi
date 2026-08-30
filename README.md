# ClimaAPI

API REST em Spring Boot que consulta o clima atual e a previsão do tempo usando a OpenWeatherMap.

## Dependências

- Java 25
- Spring Boot 4.1.1 (`spring-boot-starter-webmvc`)
- RestTemplate
- Jackson

## API Key

Criar conta em https://openweathermap.org/ e gerar uma API key.

A chave **não fica no código nem é commitada**. Duas formas de configurar, dependendo de onde o projeto for rodar:

**Local (desenvolvimento):** edite `src/main/resources/secrets.properties` e troque `sua-chave-aqui` pela sua chave real. Esse arquivo já existe no projeto e já está no `.gitignore` — pode editar e rodar, o Git nunca vai enxergar o valor real. Se ele não existir na sua cópia, é só duplicar `secrets.properties.example` e renomear.

**Deploy (Render, etc.):** defina a variável de ambiente `OPENWEATHER_API_KEY` no painel do serviço. O Spring Boot reconhece essa variável automaticamente e ela tem prioridade sobre o `secrets.properties`, então não precisa mexer em nenhum arquivo pra colocar no ar.

## Rodando

```bash
mvn clean install
mvn spring-boot:run
```

Sobe em `http://localhost:8080`.

## Endpoints

- `GET /clima` - clima atual de Belo Horizonte
- `GET /clima/{cidade}` - clima atual de uma cidade (ex: `/clima/Recife,BR`)
- `GET /clima/previsao/{cidade}` - previsão dos próximos 5 dias, de 3 em 3 horas

Exemplo de resposta do `/clima/Recife,BR`:

```json
{
  "cidade": "Recife",
  "pais": "BR",
  "temperatura": 28.5,
  "sensacaoTermica": 31.2,
  "temperaturaMinima": 27.0,
  "temperaturaMaxima": 29.0,
  "umidade": 74,
  "velocidadeVento": 4.1,
  "direcaoVento": 120,
  "condicao": "Clouds",
  "descricaoCondicao": "nuvens dispersas",
  "dataHoraConsulta": "27/08/2026 14:32:10"
}
```

Erros retornam 404 (cidade/previsão) ou 500 (`/clima`) com mensagem descrevendo o problema.

## Estrutura

```
src/main/java/com/example/ClimaAPI/
├── ClimaApiApplication.java
├── controller/Controller.java
├── service/ClimaService.java
└── objetos/
    ├── ClimaAtual.java
    ├── PrevisaoCidade.java
    └── PrevisaoDia.java
```