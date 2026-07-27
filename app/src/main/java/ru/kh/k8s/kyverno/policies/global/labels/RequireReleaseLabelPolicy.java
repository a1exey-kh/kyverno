package ru.kh.k8s.kyverno.policies.global.labels;

import com.pulumi.Context;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicy;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicyRule;

import java.util.Map;

import static ru.kh.pulumi.kubernetes.kyverno.v1.types.ValidationFailureAction.AUDIT;

/**
 * Глобальная аудит-политика: проверяет наличие метки {@code release}
 * в {@code metadata.labels} у Pod'ов во всём кластере.
 *
 * <p>Политика работает в режиме {@code AUDIT} — нарушения только логируются
 * в аудит-журнал Kyverno и не блокируют создание/обновление ресурсов.
 * Используется для верификации записей в аудит-журнале Policy Reporter.</p>
 *
 * <p>Деплоится как Kyverno {@code ClusterPolicy} (CRD {@code kyverno.io/v1}) через
 * {@link ClusterPolicy} билдер из библиотеки {@code kubernetes-support}.</p>
 */
public class RequireReleaseLabelPolicy {

    /** Предотвращает прямое создание экземпляра. */
    private RequireReleaseLabelPolicy() {
    }

    /**
     * Создаёт новый билдер для развёртывания RequireReleaseLabelPolicy.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Kyverno ClusterPolicy
     * проверки метки {@code release}.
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
         * Создаёт Kyverno ClusterPolicy для аудит-проверки метки {@code release}.
         *
         * <p>Политика проверяет, что Pod содержит метку {@code release}
         * с любым непустым значением в {@code metadata.labels}.
         * Нарушения логируются в аудит-журнал (режим {@code AUDIT}).</p>
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            ClusterPolicy.builder()
                    .withName("policy-labels--pod--release")
                    .withValidationFailureAction(AUDIT)
                    .withRule(
                            ClusterPolicyRule.builder()
                                    .withName("label--release")
                                    .withMatchKind("Pod")
                                    .withExcludeNamespaces(
                                            "kube-system"
                                    )
                                    .withValidateMessage(
                                            "Метка 'release' обязательна для всех Pod'ов."
                                    )
                                    .withValidatePattern(validatePattern())
                                    .build()
                    )
                    .build();

            context.log().info("ReleasePolicy ✅");
        }

        private static Map<String, Object> validatePattern() {
            return Map.of(
                    "metadata", Map.of(
                            "labels", Map.of("release", "?*")
                    )
            );
        }
    }
}
