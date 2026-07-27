# AGENTS.md

## Project overview

**k8s.apps.kyverno** — Infrastructure-as-Code проект, деплоящий **[Kyverno](https://kyverno.io)** (CNCF-graduated policy engine) и **[Policy Reporter](https://kyverno.github.io/policy-reporter)** (панель мониторинга политик) на Kubernetes-кластер `k8s01` через **Pulumi** (Java).

Проект не содержит исходного кода Kyverno или Policy Reporter — только декларативную конфигурацию развёртывания.

---

## Tech stack

| Layer | Technology | Version |
|-------|------------|---------|
| IaC runtime | Pulumi (Java SDK) | `com.pulumi:pulumi:1.0.0` |
| Kubernetes provider | Pulumi Kubernetes | `com.pulumi:kubernetes:4.22.0` |
| Internal libs | `ru.kh.pulumi:pulumi-support` | `0.1.0` |
| Internal libs | `ru.kh.pulumi:kubernetes-support` | `0.2.0` |
| Language | Java | 17 |
| Build system | Gradle | 7.5.1 |
| Testing | JUnit 5 + Pulumi Test Framework | 5.10.0 |
| Helm (via Pulumi) | Kyverno chart | 3.8.2 |
| Helm (via Pulumi) | Policy Reporter chart | 3.9.0 |
| Target cluster | Kubernetes context | `k8s01-local` |

---

## Directory structure

```
kyverno/
├── app/                          # Единственная Gradle-подсборка
│   ├── build.gradle              # Зависимости, mainClass, тесты
│   └── src/
│       ├── main/
│       │   ├── java/ru/kh/k8s/kyverno/
│       │   │   ├── App.java              # Точка входа: Pulumi.run(App::stack)
│       │   │   └── services/
│       │   │       ├── Kyverno.java      # Деплой Helm-чарта Kyverno 3.8.2
│       │   │       └── PolicyReporter.java # Деплой Helm-чарта Policy Reporter 3.9.0
│       │   └── resources/
│       │       ├── kyverno/helm/
│       │       │   └── values.yaml       # Override-значения для Kyverno (prod)
│       │       └── policy-reporter/helm/
│       │           └── values.yaml       # Override-значения для Policy Reporter (prod)
│       └── test/
│           └── java/ru/kh/k8s/kyverno/mock/
│               └── ReleaseTest.java      # Проверяет оба Helm-релиза (kyverno + policy-reporter)
├── helm/                          # Локальные копии upstream-чартов
│   ├── kyverno/
│   │   └── kyverno/               # Kyverno 3.8.2 (Chart.yaml, values.yaml, templates/)
│   │       ├── Chart.yaml
│   │       ├── values.yaml        # Полный набор дефолтных значений
│   │       ├── charts/            # Sub-charts: crds, reports-server, grafana и др.
│   │       └── templates/         # 130+ Helm-шаблонов
│   └── policy-reporter/
│       └── policy-reporter/       # Policy Reporter 3.9.0
│           ├── Chart.yaml
│           ├── values.yaml        # Полный набор дефолтных значений
│           └── templates/
├── Pulumi.yaml                    # Pulumi project: k8s.apps.kyverno, runtime: java
├── Pulumi.k8s01.yaml              # Stack-конфиг: kubernetes:context = k8s01-local
├── settings.gradle                # rootProject.name = 'kyverno', include('app')
├── gradlew / gradlew.bat          # Gradle Wrapper
└── .gitignore                     # Игнорирует .gradle, build/, .idea/, .kotlin/, .vscode, .DS_Store
```

---

## Architecture & deployment flow

```
App.main()
  → Pulumi.run(App::stack)
      1. Kyverno.builder()       → Helm release "kyverno" v3.8.2, namespace "kyverno"
         .context(ctx).build()     с контроллерами: Admission, Background, Cleanup, Reports, Reports Server
      2. PolicyReporter.builder() → Helm release "policy-reporter" v3.9.0, namespace "kyverno"
         .context(ctx).build()     с UI-дашбордом и Kyverno-плагином,
                                   ingress на kyverno.a1kh.ru (nginx, TLS)
```

### Kyverno

- **Chart**: `kyverno/kyverno:3.8.2` (appVersion `v1.18.2`)
- **Namespace**: `kyverno`
- **Контроллеры**: admissionController, backgroundController, cleanupController, reportsController (все включены)
- **Reports Server**: включён (`reportsServer.enabled: true`)
- **Grafana**: дашборды включены (`grafana.enabled: true`)
- **Metrics**: ServiceMonitor для всех контроллеров
- **Config**: resourceFilters исключают системные ресурсы и ресурсы самого чарта

### Policy Reporter

- **Chart**: `policy-reporter/policy-reporter:3.9.0`
- **Namespace**: `kyverno`
- **UI**: включён (`ui.enabled: true`), версия `2.7.0`
- **Kyverno plugin**: включён (`plugin.kyverno.enabled: true`) — отображает BlockReports
- **Ingress**: `kyverno.a1kh.ru`, nginx ingress class, TLS (секрет `kyverno-server-tls`)
- **Prometheus ServiceMonitor**: включён
- **Grafana**: дашборды Overview, PolicyReport, ClusterPolicyReport

---

## Commands

### Build

```bash
./gradlew build
```

Собирает проект (компиляция без запуска тестов — используйте `build -x test` для быстрой сборки).

### Test

```bash
./gradlew test
```

Запускает юнит-тесты с мок-провайдерами Pulumi:
- `ReleaseTest` — проверяет, что оба Helm-релиза (Kyverno + Policy Reporter) создаются с правильными именами, неймспейсами и source URL.

**Важно**: тесты используют `PulumiTest` framework с `SimpleMocks` — реальных вызовов Kubernetes API нет.

### Deploy

```bash
./gradlew build && java -jar app/build/libs/app.jar
```

Или запуск через Gradle:

```bash
./gradlew run
```

Pulumi подключается к Kubernetes-контексту `k8s01-local`, состояние хранится в S3 (`s3://pulumi.k8s.apps.kyverno`, endpoint `192.168.100.52:9000`).

---

## Key conventions

### Builder pattern

Все сервисы (Kyverno, PolicyReporter) используют паттерн Builder:

```java
Kyverno.builder()
    .context(context)
    .build();
```

Каждый builder принимает `Context` через `.context()` и вызывает Pulumi API в методе `build()`.

### Pulumi context injection

`App.stack(Context context)` получает `Context` от `Pulumi.run()`.  
Контекст пробрасывается во все билдеры и используется внутри `build()` для вызова Pulumi resource API и логирования.

### Helm chart source

Чарты деплоятся через кастомную internal-библиотеку `ru.kh.pulumi.kubernetes.helm.v3.Release`, а не через стандартный `com.pulumi.kubernetes.helm.v3`. API отличается:
- Метод `.withChart(new Chart(name, repoUrl, version))` вместо стандартных `.withChart()/.withVersion()/.withRepo()`.
- Внутренняя библиотека знает, как ходить в локальный Nexus-прокси (`192.168.100.51:8081`).

### Resource naming

Ресурсы именуются по схеме: `<имя>_<тип>` (например, `kyverno_Release`).

---

## Private repository

Проект зависит от приватного Maven-репозитория:
```
http://192.168.100.51:8081/repository/maven-public
```
Все зависимости (включая `com.pulumi:*` и `ru.kh.pulumi:*`) проксируются через этот Nexus. Без доступа к сети `192.168.100.0/24` сборка невозможна.

---

## What NOT to do

- **Не трогать `helm/` директорию** — это зафиксированные копии upstream-чартов Kyverno 3.8.2 и Policy Reporter 3.9.0. Изменения в Helm-шаблонах делаются через override `values.yaml` в `app/src/main/resources/`.
- **Не менять `Pulumi.k8s01.yaml` без явной необходимости** — содержит конфигурацию стека (kubernetes context + encryption salt).
- **Не коммитить build-артефакты** — `build/` и `.gradle/` в `.gitignore`.
- **Не редактировать `gradle-wrapper.jar`** — бинарный файл Gradle Wrapper.
