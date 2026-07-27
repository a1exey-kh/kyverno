#!/bin/bash

ROOT_PATH=$(pwd)
WORK_PATH="$ROOT_PATH"

MIRROR_DOCKER_REGISTRY_NAME="registry.a1kh.ru"

HELM_CHART_REPO_NAME='policy-reporter_repo'
HELM_CHART_REPO_URL='http://192.168.100.51:8081/repository/helm-proxy-policy-reporter-kyverno.github.io'
HELM_CHART_NAME='policy-reporter'
HELM_CHART_VERSION='3.9.0'
HELM_CHART_VALUES_FILE="${ROOT_PATH}/../../app/src/main/resources/policy-reporter/helm/values.yaml"
HELM_CHART="${HELM_CHART_NAME}-${HELM_CHART_VERSION}"

NAMESPACE='kyverno'
MANIFEST_FILE_NAME="service.yaml"

function helm_template {
  cd "${WORK_PATH}" || exit
  helm repo add ${HELM_CHART_REPO_NAME} ${HELM_CHART_REPO_URL} && helm repo update
  helm template ${HELM_CHART_REPO_NAME}/${HELM_CHART_NAME} --name-template ${HELM_CHART_NAME} --version ${HELM_CHART_VERSION} --namespace ${NAMESPACE} -f "${HELM_CHART_VALUES_FILE}" --skip-tests --force > "${MANIFEST_FILE_NAME}"
  helm pull ${HELM_CHART_REPO_NAME}/${HELM_CHART_NAME} --version ${HELM_CHART_VERSION} && tar -xf ${HELM_CHART}.tgz && rm -rf ${HELM_CHART}.tgz
  helm repo remove ${HELM_CHART_REPO_NAME}
}

function docker_mirror {
  cd "${WORK_PATH}" || exit

  echo "Public Images"
  cat ${MANIFEST_FILE_NAME} | grep "image:" | sed 's/^ *image: *//;s/ *$//' | tr -d '"' | sort | uniq

  for public_image in $(cat ${MANIFEST_FILE_NAME} | grep "image:" | sed 's/^ *image: *//;s/ *$//' | tr -d '"' | sort | uniq); do
    private_image="${MIRROR_DOCKER_REGISTRY_NAME}/${public_image}"

    docker pull "${public_image}"
    docker tag  "${public_image}" "${private_image}"
    docker push "${private_image}"
  done
}

helm_template
#docker_mirror
