# k8s.apps.kyverno

Pulumi-based Infrastructure-as-Code проект для развёртывания **[Kyverno](https://kyverno.io)** (CNCF policy engine для Kubernetes) и **Policy Reporter** (веб-панель для просмотра политик и нарушений) на кластере **k8s01**.

## Что делает

- Устанавливает **Kyverno 3.8.2** через Helm chart в namespace `kyverno`:
  - Admission controller — валидация и мутация ресурсов по политикам
  - Background controller — фоновые проверки существующих ресурсов
  - Cleanup controller — автоматическая очистка по политикам
  - Reports controller — сбор и агрегация отчётов о нарушениях
  - Reports server — API для доступа к отчётам
  - Grafana dashboard — мониторинг политик через Prometheus
- Устанавливает **Policy Reporter 3.9.0** через Helm chart в namespace `kyverno`:
  - UI — веб-интерфейс для просмотра PolicyReports и ClusterPolicyReports
  - Kyverno plugin — интеграция с Kyverno для отображения BlockReports
  - **Ingress** на `kyverno.a1kh.ru` (nginx, TLS, force-redirect)

## Требования

- **Java 17**
- **Gradle** (используется wrapper — `./gradlew`)
- Доступ к приватному Maven-репозиторию `192.168.100.51:8081`
- Kubernetes-кластер с контекстом `k8s01-local` и настроенным nginx-ingress
- Pulumi CLI (состояние в S3 — `192.168.100.52:9000`)

## Быстрый старт

```bash
# Сборка
./gradlew build

# Тесты (мок-режим, реальный кластер не нужен)
./gradlew test

# Развёртывание
./gradlew run
```

## Архитектура

```
App.main()
  → Pulumi.run(App::stack)
      1. Helm Release "kyverno" v3.8.2 → namespace kyverno
         Admission controller, Background/Reports/Cleanup controllers,
         Reports server, Grafana dashboard
      2. Helm Release "policy-reporter" v3.9.0 → namespace kyverno
         UI dashboard, Kyverno plugin, Ingress: kyverno.a1kh.ru (TLS, nginx)
```

## Структура проекта

```
├── app/                          # Исходный код (Gradle subproject)
│   ├── build.gradle              # Java 17, Pulumi SDK, JUnit 5
│   └── src/
│       ├── main/java/.../        # App.java, Kyverno.java, PolicyReporter.java
│       ├── main/resources/       # Prod values.yaml (override Helm)
│       └── test/                 # Мок-тесты Pulumi
├── helm/                         # Локальные копии Helm-чартов
├── Pulumi.yaml                   # Pulumi project (k8s.apps.kyverno)
└── Pulumi.k8s01.yaml             # Stack config (kubernetes:context = k8s01-local)
```

## Стек технологий

| Компонент | Технология |
|-----------|------------|
| IaC | Pulumi (Java) |
| Kubernetes API | `com.pulumi:kubernetes:4.22.0` |
| Helm-деплой | `ru.kh.pulumi:kubernetes-support` |
| Тесты | JUnit 5 + Pulumi Test Framework (мок-провайдеры) |
| Policy engine | Kyverno 3.8.2 (CNCF Graduated) |
| Веб-интерфейс | Policy Reporter 3.9.0 |
| Хранилище состояния | S3 (192.168.100.52:9000) |

## Ingress

- **Хост**: `kyverno.a1kh.ru`
- **Ingress controller**: nginx
- **TLS**: включён (force-redirect)
- **TLS Secret**: `kyverno-server-tls`
- **ServiceMonitor (Prometheus)**: включён
