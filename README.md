# 🛰️ COSMOMATRIX - CENTRAL DE DADOS ESPACIAIS

**Cliente REST para APIs Espaciais**

---

## 📋 DESCRIÇÃO GERAL

Cosmomatrix é uma aplicação desktop desenvolvida em Java com JavaFX que integra dados de múltiplas APIs REST relacionadas a exploração espacial. A aplicação consome informações de:

1. **SpaceX Launches API** - Próximos lançamentos espaciais
2. **NASA APOD API** - Imagem Astronômica do Dia
3. **NASA Mars Rover Photos API** - Fotos dos rovers em Marte
4. **Dados de Missões Chinesas (CNSA)** - Informações sobre satélites e missões

### Tecnologias Utilizadas

- Java 17
- JavaFX 17.0.2
- Maven para gerenciamento de dependências
- Jackson para deserialização JSON
- Apache HttpClient 5 para requisições HTTP

---

## 🔌 DESCRIÇÃO DAS APIs REST UTILIZADAS

### 1. SPACEX LAUNCHES API

#### Descrição Geral
API pública da SpaceX que fornece informações sobre lançamentos espaciais, incluindo próximos lançamentos, foguetes utilizados, datas e locais.

#### URL do Recurso
```
GET https://api.spacexdata.com/v4/launches/upcoming
```

#### Método HTTP
`GET`

#### Autenticação
Não requer autenticação. API pública e gratuita.

#### Exemplo de Representação do Recurso (JSON)

```json
[
  {
    "id": "5f8399fb818d8b59f5740d43",
    "name": "Starlink-15 (v1.0)",
    "date_utc": "2020-10-24T15:31:00.000Z",
    "date_local": "2020-10-24T11:31:00-04:00",
    "flight_number": 110,
    "upcoming": true,
    "rocket": "5e9d0d95eda69973a809d1ec",
    "launchpad": "5e9e4502f509094188566f88",
    "details": "Detalhes da missão",
    "success": null
  }
]
```

#### Documentação
https://github.com/r-spacex/SpaceX-API

---

### 2. NASA APOD (ASTRONOMY PICTURE OF THE DAY) API

#### Descrição Geral
API da NASA que retorna a imagem astronômica do dia com título, descrição e URL da imagem. Atualizada diariamente.

#### URL do Recurso
```
GET https://api.nasa.gov/planetary/apod?api_key={YOUR_API_KEY}
```

#### Método HTTP
`GET`

#### Autenticação
Requer chave de API (`api_key`) como parâmetro de query.  
Chave pode ser obtida gratuitamente em: https://api.nasa.gov/  
Chave demo disponível: `DEMO_KEY` (mas com limite de requisições)

#### Exemplo de Representação do Recurso (JSON)

```json
{
  "date": "2025-12-11",
  "explanation": "Descrição detalhada da imagem...",
  "hdurl": "https://apod.nasa.gov/apod/image/2512/NGC1532_hd.jpg",
  "media_type": "image",
  "service_version": "v1",
  "title": "Galaxies in the River",
  "url": "https://apod.nasa.gov/apod/image/2512/NGC1532_1024.jpg"
}
```

#### Parâmetros Opcionais
- `date=YYYY-MM-DD` (para buscar imagem de uma data específica)
- `hd=true` (retornar URL de alta resolução)

#### Documentação
https://api.nasa.gov/

---

### 3. NASA MARS ROVER PHOTOS API

#### Descrição Geral
API da NASA que fornece fotos tiradas pelos rovers em Marte (Curiosity, Perseverance, Opportunity, Spirit). Permite buscar fotos por sol (dia marciano) ou data terrestre.

#### URL do Recurso
```
GET https://api.nasa.gov/mars-photos/api/v1/rovers/{rover}/photos?sol={sol}&api_key={YOUR_API_KEY}
```

#### Método HTTP
`GET`

#### Parâmetros de URL
- `{rover}`: Nome do rover (curiosity, perseverance, opportunity, spirit)
- `{sol}`: Dia marciano (sol) para buscar fotos

#### Parâmetros de Query
- `api_key`: Chave de API da NASA (obrigatório)
- `camera`: (opcional) Filtro por câmera específica
- `earth_date`: (opcional) Data terrestre no formato YYYY-MM-DD

#### Autenticação
Requer chave de API da NASA.

#### Exemplo de Representação do Recurso (JSON)

```json
{
  "photos": [
    {
      "id": 102693,
      "sol": 100,
      "camera": {
        "id": 20,
        "name": "FHAZ",
        "rover_id": 5,
        "full_name": "Front Hazard Avoidance Camera"
      },
      "img_src": "http://mars.jpl.nasa.gov/msl-raw-images/proj/msl/redops/ods/surface/sol/01000/opgs/edr/fcam/FLB_486265257EDR_F0481570FHAZ00323M_.JPG",
      "earth_date": "2015-05-30",
      "rover": {
        "id": 5,
        "name": "Curiosity",
        "landing_date": "2012-08-06",
        "launch_date": "2011-11-26",
        "status": "active"
      }
    }
  ]
}
```

#### Documentação
https://api.nasa.gov/

---

### 4. DADOS DE MISSÕES CHINESAS (CNSA/RapidAPI)

#### Descrição Geral
Informações sobre missões espaciais chinesas, incluindo satélites, estações espaciais e lançamentos. Utiliza APIs disponíveis através do RapidAPI ou dados mock de missões conhecidas como fallback.

#### Autenticação
Requer chave RapidAPI configurada no arquivo `config.properties`.  
Se não configurada, a aplicação utiliza dados mock de missões chinesas conhecidas (Tiangong, Tianwen-1, Chang'e 5, Chang'e 4).

#### Dados Mock Incluídos
- **Tiangong Space Station** - Estação espacial chinesa
- **Tianwen-1** - Missão a Marte
- **Chang'e 5** - Missão de retorno de amostras lunares
- **Chang'e 4** - Pouso no lado oculto da Lua

#### Exemplo de Representação do Recurso (JSON - Mock Data)

```json
{
  "id": "1",
  "name": "Tiangong Space Station",
  "status": "Operational",
  "launchDate": "2021-04-29",
  "description": "Estação espacial modular chinesa em órbita baixa da Terra",
  "country": "China",
  "operator": "CNSA"
}
```

---

## ⚙️ REQUISITOS DO SISTEMA

1. Java Development Kit (JDK) 17 ou superior instalado
2. Maven 3.6 ou superior instalado
3. Conexão com a Internet (para acessar as APIs)
4. (Opcional) Chave de API da NASA:
   - Acesse: https://api.nasa.gov/
   - Registre-se gratuitamente para obter sua chave
   - Ou use `DEMO_KEY` (com limite de requisições)

---

## 🔧 CONFIGURAÇÃO INICIAL

### 1. Clone o repositório ou extraia o projeto

```bash
git clone <url-do-repositório>
cd cosmomatrix
```

### 2. Configure as chaves de API (opcional, mas recomendado)

Edite o arquivo: `src/main/resources/config.properties`

```properties
nasa_api_key=SUA_CHAVE_AQUI
rapidapi_key=SUA_CHAVE_RAPIDAPI_AQUI
rapidapi_host=cnsa-space-api.p.rapidapi.com
```

**Nota:** Se não configurar, a aplicação usará `DEMO_KEY` automaticamente para a NASA. Para missões chinesas, serão usados dados mock.

### 3. Usar arquivo template

Se o arquivo `config.properties` não existir, você pode copiar o template:

```bash
cp src/main/resources/config.properties.template src/main/resources/config.properties
```

Depois edite com suas chaves de API.

---

## 🏗️ COMPILAÇÃO DO PROJETO

### Via Terminal

No terminal, navegue até o diretório do projeto e execute:

```bash
mvn clean compile
```

### Via NetBeans

1. Abra o projeto no NetBeans
2. Clique com botão direito no projeto
3. Selecione "Build"

---

## 🚀 EXECUÇÃO DA APLICAÇÃO

### MÉTODO 1: Via Maven (Recomendado)

Execute o comando:

```bash
mvn javafx:run
```

### MÉTODO 2: Via NetBeans

1. Clique com botão direito no projeto
2. Selecione "Run"
3. Ou use o atalho `F6`

### MÉTODO 3: Executar JAR Gerado

#### Gerar JAR Executável

```bash
mvn clean package
```

O JAR será gerado em: `target/cosmomatrix-1.0-SNAPSHOT.jar`

#### Executar o JAR

```bash
java -jar target/cosmomatrix-1.0-SNAPSHOT.jar
```

**Nota:** Certifique-se de que o arquivo `config.properties` está no classpath ou dentro do JAR.

---

## 🧪 TESTE OPERACIONAL DA IMPLEMENTAÇÃO

### Teste via Classe TestClient

Execute a classe `TestClient` para testar todas as APIs:

```bash
mvn exec:java -Dexec.mainClass="br.prandini.cosmomatrix.TestClient"
```

Ou via NetBeans:
1. Abra a classe `TestClient.java`
2. Clique com botão direito
3. Selecione "Run File"

### Teste Manual via Interface

1. Execute a aplicação JavaFX
2. Navegue pelas abas:
   - **🚀 SpaceX Launches**: Clique em "Carregar Lançamentos"
   - **🌌 NASA APOD**: Clique em "Carregar Imagem do Dia"
   - **🔴 Mars Rover Photos**: Selecione um rover, insira um sol (ex: 100), clique em "Buscar Fotos"
   - **🇨🇳 Missões Chinesas**: Clique em "Carregar Missões"

### Verificação Esperada

- ✅ Lista de lançamentos SpaceX é exibida
- ✅ Imagem astronômica do dia é carregada com título e explicação
- ✅ Fotos do rover são exibidas em grid
- ✅ Missões chinesas são listadas com informações detalhadas

---

## 📁 ESTRUTURA DO PROJETO

```
cosmomatrix/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/prandini/cosmomatrix/
│   │   │       ├── Main.java                    # Classe principal JavaFX
│   │   │       ├── TestClient.java              # Classe de teste das APIs
│   │   │       ├── config/
│   │   │       │   └── ConfigManager.java       # Gerenciador de configurações
│   │   │       ├── controller/
│   │   │       │   └── MainController.java      # Controller da interface
│   │   │       ├── model/
│   │   │       │   ├── Launch.java              # Modelo para lançamentos SpaceX
│   │   │       │   ├── Apod.java                # Modelo para APOD
│   │   │       │   ├── MarsPhoto.java           # Modelo para fotos de Marte
│   │   │       │   ├── MarsPhotoResponse.java   # Resposta da API de Marte
│   │   │       │   ├── Satellite.java           # Modelo para satélites
│   │   │       │   └── SatelliteResponse.java   # Resposta da API CNSA
│   │   │       └── service/
│   │   │           ├── HttpClientUtil.java      # Utilitário HTTP
│   │   │           ├── SpacexService.java       # Serviço SpaceX
│   │   │           ├── NasaApodService.java     # Serviço NASA APOD
│   │   │           ├── NasaRoverService.java    # Serviço NASA Rover
│   │   │           └── CnsaService.java         # Serviço CNSA
│   │   └── resources/
│   │       ├── fxml/
│   │       │   └── main.fxml                    # Layout da interface
│   │       ├── css/
│   │       │   └── styles.css                   # Estilos da aplicação
│   │       ├── config.properties                # Configurações (chaves de API)
│   │       └── config.properties.template       # Template de configuração
│   └── test/
├── pom.xml                                       # Configuração Maven
└── README.md                                     # Este arquivo
```

---

## 🎨 CARACTERÍSTICAS DA INTERFACE

### Design Futurista

A interface utiliza um tema futurista inspirado em interfaces de controle espacial:

- **Paleta de Cores:**
  - Azul neon (#00D1FF)
  - Roxo cósmico (#6A4BFF)
  - Space black (#0A0F1A)
  - Texto branco suave (#E5F7FF)

- **Tipografia:**
  - Orbitron para títulos (fonte futurista geométrica)
  - Inter para textos legíveis

- **Efeitos Visuais:**
  - Glassmorphism nos cards
  - Bordas iluminadas com glow
  - Animações suaves de hover
  - Sombras coloridas com efeito neon

### Funcionalidades

- Interface tabular para navegação entre diferentes APIs
- Cards informativos com detalhes completos
- Carregamento assíncrono de dados
- Exibição de imagens otimizada
- Mensagens de status e erro visuais

---

## 🐛 SOLUÇÃO DE PROBLEMAS

### Erro: "JavaFX runtime components are missing"

**Solução:** Certifique-se de estar usando `mvn javafx:run` ou o JAR gerado com o plugin shade.

### Erro: "Chave da API NASA não configurada"

**Solução:** 
1. Obtenha uma chave gratuita em https://api.nasa.gov/
2. Configure no arquivo `src/main/resources/config.properties`

### Erro: Imagens não carregam

**Solução:** Verifique sua conexão com a Internet. As imagens são carregadas diretamente das APIs.

### Erro: Nenhuma foto encontrada no Mars Rover

**Solução:** Alguns valores de sol podem não ter fotos. Tente valores diferentes (ex: 100, 50, 1) ou use uma data terrestre específica.

---

## 📝 NOTAS IMPORTANTES

1. **Limite de Requisições:**
   - API da NASA com `DEMO_KEY`: Limite de 50 requisições por hora
   - Recomendado usar chave própria para evitar limites

2. **Dados Mock:**
   - Missões chinesas usam dados mock se a API RapidAPI não estiver configurada
   - Dados mock incluem missões conhecidas da CNSA

3. **Conexão com Internet:**
   - A aplicação requer conexão ativa para acessar as APIs
   - Sem conexão, nenhum dado será carregado

---

## 👥 EQUIPE

- **Membros:**
- Kaio Prandini
- Matheus Jonas

---

## 📄 LICENÇA

Este projeto foi desenvolvido para fins educacionais.

---

## 🔗 LINKS ÚTEIS

- **NASA APIs:** https://api.nasa.gov/
- **SpaceX API:** https://github.com/r-spacex/SpaceX-API
- **RapidAPI:** https://rapidapi.com/
- **JavaFX:** https://openjfx.io/
- **Maven:** https://maven.apache.org/

---

**🛰️ Explore o espaço com o Cosmomatrix! 🚀**

