

# 🎫 Cache Distribuído com Redis e Controle de Concorrência

## Sistema de Venda de Ingressos Escalável e Consistente

[![Java](https://img.shields.io/badge/Java-17-blue.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.13-brightgreen.svg)]()
[![Redis](https://img.shields.io/badge/Redis-7.2-red.svg)]()
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)]()
[![Docker](https://img.shields.io/badge/Docker-24.0-blue.svg)]()

---

## 📋 Visão Geral

Sistema de venda de ingressos projetado para ambientes concorrentes, demonstrando estratégias reais de **controle de concorrência**, **cache distribuído** e **consistência de dados**.

O projeto resolve problemas clássicos como **Race Condition** utilizando:

- Lock distribuído (Redis + Redisson)
- Lock otimista (JPA @Version)
- Lock pessimista (Banco de dados)
- Cache distribuído (Redis)

---

## 🎯 Problema: Concorrência em Sistemas Reais

### Fluxo com Race Condition (erro)

```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant T2 as Thread 2
    participant DB as Banco

    T1->>DB: Verifica estoque (10)
    T2->>DB: Verifica estoque (10)
    T1->>DB: Compra 1 (estoque = 9)
    T2->>DB: Compra 1 (estoque = 9 ❌)
```

👉 Resultado: inconsistência (estoque incorreto)

---

## ✅ Estratégias de Solução

### 1. Lock Distribuído (Redis)

```mermaid
sequenceDiagram
    participant App
    participant Redis
    participant DB

    App->>Redis: Acquire Lock
    Redis-->>App: Lock OK
    App->>DB: Atualiza estoque
    App->>Redis: Release Lock
```

---

### 2. Lock Otimista (Versionamento)

```mermaid
flowchart TD
    A[Buscar registro com versão] --> B[Tentar atualizar]
    B -->|Versão igual| C[Atualiza com sucesso]
    B -->|Versão diferente| D[Erro de concorrência]
```

---

### 3. Lock Pessimista (Banco)

```mermaid
flowchart TD
    A[SELECT FOR UPDATE] --> B[Bloqueia linha]
    B --> C[Atualiza dados]
    C --> D[Libera lock]
```

---

## 🏗️ Arquitetura

```mermaid
flowchart TB
    Client[Cliente / Postman] --> Controller
    Controller --> Service
    Service --> Cache[Redis Cache]
    Service --> Lock[Redisson Lock]
    Service --> DB[(PostgreSQL)]

    Cache --> Redis[(Redis)]
    Lock --> Redis
```

---

## 🚀 Stack Tecnológica

| Camada | Tecnologia |
|--------|------------|
| Backend | Java 17 + Spring Boot |
| Cache | Redis |
| Lock Distribuído | Redisson |
| Persistência | PostgreSQL + JPA |
| Infra | Docker |
| Build | Maven |

---

## ⚙️ Setup Rápido

### 1. Subir infraestrutura

```bash
cd docker
docker-compose up -d
```

---

### 2. Executar aplicação

```bash
./mvnw spring-boot:run
```

---

### 3. Testar API

```bash
curl http://localhost:8080/api/eventos/1/com-cache
```

---

## 📚 Endpoints Principais

### 🎯 Eventos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/eventos/{id}/com-cache` | Busca com cache |
| GET | `/api/eventos/{id}/sem-cache` | Busca sem cache |
| GET | `/api/eventos/{id}/estoque` | Ver estoque |

---

### 💳 Compras

```json
POST /api/compras
{
  "eventoId": 1,
  "quantidade": 1,
  "tipoLock": "REDIS"
}
```

---

### 🧪 Teste de Concorrência

```bash
POST /api/teste/race/{eventoId}?quantidadeThreads=15&tipoLock=REDIS
```

---

## 🔄 Fluxo de Compra (com Lock Redis)

```mermaid
sequenceDiagram
    participant Cliente
    participant API
    participant Redis
    participant DB

    Cliente->>API: Solicita compra
    API->>Redis: Tenta adquirir lock
    Redis-->>API: Lock concedido
    API->>DB: Atualiza estoque
    API->>Redis: Libera lock
    API-->>Cliente: Compra confirmada
```

---

## ⚡ Cache em Ação

```mermaid
flowchart TD
    A[Request] --> B{Cache existe?}
    B -->|Sim| C[Retorna do Redis ⚡]
    B -->|Não| D[Consulta banco 🐢]
    D --> E[Salva no cache]
    E --> C
```

---

## 🧪 Cenários de Teste

### 1. Cache

- Primeira requisição → lenta (~2s)
- Segunda → rápida (~ms)

---

### 2. Concorrência

```mermaid
flowchart TD
    A[15 Threads] --> B[10 ingressos]
    B --> C[10 sucessos]
    B --> D[5 falhas]
```

---

### 3. Comparação de Locks

| Tipo | Performance | Consistência | Uso |
|------|------------|-------------|-----|
| Redis | ⭐⭐⭐⭐ | Alta | Distribuído |
| Otimista | ⭐⭐⭐ | Média | Baixa concorrência |
| Pessimista | ⭐⭐ | Alta | Operações críticas |

---

## 📊 Observabilidade

- Redis Insight → `localhost:5540`
- PostgreSQL → porta `5432`
- Logs detalhados por operação

---

## 📂 Estrutura do Projeto

```mermaid
flowchart TD
    Root --> Docker
    Root --> Src
    Src --> Controller
    Src --> Service
    Src --> Repository
    Src --> Model
    Src --> DTO
```

## ⚡ Quick Start (5 min)

```bash
# Infra
docker-compose up -d

# App
./mvnw spring-boot:run

# Teste
curl http://localhost:8080/api/eventos/1/com-cache
```

---

## 🎯 Resumo

- Resolve concorrência em sistemas reais
- Demonstra 3 estratégias de lock
- Usa cache distribuído para performance
- Simula cenários de alta carga

---

## 🧠 Insight Principal

> Em sistemas distribuídos, **consistência e performance competem** — o segredo está em escolher a estratégia de lock correta para cada cenário.

---
  

## 🚀 Roadmap

- Retry automático (lock otimista)
- Mensageria (RabbitMQ [rabbitmq-processor](https://github.com/MarcosGabrielL/rabbitmq-processor)/Kafka [Click-Tracker](https://github.com/MarcosGabrielL/Click-Tracker))
- Observabilidade (Prometheus + Grafana [monitoramento_api](https://github.com/MarcosGabrielL/monitoramento_api))
- Autenticação JWT ([Spring-Boot-Registration-and-Login](https://github.com/MarcosGabrielL/Spring-Boot-Registration-and-Login))
- CI/CD
- Kubernetes

---