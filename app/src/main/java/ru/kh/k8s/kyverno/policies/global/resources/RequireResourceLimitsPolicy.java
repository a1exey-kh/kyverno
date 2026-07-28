package ru.kh.k8s.kyverno.policies.global.resources;

import com.pulumi.Context;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicy;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicyRule;

import java.util.List;
import java.util.Map;

import static ru.kh.pulumi.kubernetes.kyverno.v1.types.ValidationFailureAction.AUDIT;

/**
 * Глобальная аудит-политика: проверяет наличие {@code resources.requests}
 * и {@code resources.limits} для cpu и memory у всех контейнеров Pod'ов.
 *
 * <p>Политика работает в режиме {@code AUDIT} — нарушения только логируются
 * в аудит-журнал Kyverno и не блокируют создание/обновление ресурсов.</p>
 *
 * <p>Системный неймспейс {@code kube-system} исключён из проверки.</p>
 *
 * <p>Деплоится как Kyverno {@code ClusterPolicy} (CRD {@code kyverno.io/v1}) через
 * {@link ClusterPolicy} билдер из библиотеки {@code kubernetes-support}.</p>
 */
public class RequireResourceLimitsPolicy {

    /** Предотвращает прямое создание экземпляра. */
    private RequireResourceLimitsPolicy() {
    }

    /**
     * Создаёт новый билдер для развёртывания RequireResourceLimitsPolicy.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Kyverno ClusterPolicy
     * проверки ресурсов контейнеров.
     *
     * <p>Обязательный параметр: {@link #context(Context)}.</p>
     */
    public static final class Builder {

        /** Контекст Pulumi для логирования. */
        private Context context;

        /**
         * Устанавливает контекст Pulumi.
         *
         * @param context контекст выполнения Pulumi
         * @return этот билдер для цепочки вызовов
         */
        public Builder context(Context context) {
            this.context = context;
            return this;
        }

        /**
         * Создаёт Kyverno ClusterPolicy для аудит-проверки ресурсов контейнеров.
         *
         * <p>Политика проверяет, что каждый контейнер в Pod содержит
         * {@code resources.requests} и {@code resources.limits} для cpu и memory.
         * Нарушения логируются в аудит-журнал (режим {@code AUDIT}).</p>
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            ClusterPolicy.builder()
                    .withName("policy-resources--pod--require-limits")
                    .withValidationFailureAction(AUDIT)
                    .withRule(
                            ClusterPolicyRule.builder()
                                    .withName("resources--require-limits")
                                    .withMatchKind("Pod")
                                    .withExcludeNamespaces(
                                            "kube-system"
                                    )
                                    .withValidateMessage(
                                            "Укажите resources.requests и resources.limits для cpu и memory."
                                    )
                                    .withValidatePattern(validatePattern())
                                    .build()
                    )
                    .build();

            context.log().info("RequireResourceLimitsPolicy ✅");
        }

        private static Map<String, Object> validatePattern() {
            return Map.of(
                    "spec", Map.of(
                            "containers", List.of(
                                    Map.of(
                                            "name", "?*",
                                            "resources", Map.of(
                                                    "requests", Map.of(
                                                            "cpu", "?*",
                                                            "memory", "?*"
                                                    ),
                                                    "limits", Map.of(
                                                            "cpu", "?*",
                                                            "memory", "?*"
                                                    )
                                            )
                                    )
                            )
                    )
            );
        }
    }
}
