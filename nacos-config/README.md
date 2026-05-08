# Stage 2 Nacos Config Guide

> This folder stores local templates for Nacos dataId content.

## Naming Convention

- dataId pattern: `${spring.application.name}-${profile}.yaml`
- profile default: `dev`
- examples:
  - `gateway-service-dev.yaml`
  - `user-service-dev.yaml`
  - `product-service-dev.yaml`
  - `order-service-dev.yaml`
  - `sky-server-dev.yaml`

## Governance Convention

- group: `SKY_GROUP`
- namespace: empty string for the default public namespace (or an env-specific namespace id)
- file-extension: `yaml`
- one service maps to one primary dataId in this stage

## Notes

- Keep `sky-common` unchanged during this migration stage.
- Keep shared API contracts in `common-api` only.
- Apply the same naming and grouping rules to all new services.
