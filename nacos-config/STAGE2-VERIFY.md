# Stage 2 Live Verification Checklist

> This checklist verifies discovery + config center + governance after Nacos is up.

## 1) Start Nacos

- Start standalone Nacos server on `127.0.0.1:8848`.
- Ensure login account is available (`nacos/nacos` by default).

## 2) Create dataId configs

- Import these templates into Nacos Config:
  - `gateway-service-dev.yaml`
  - `user-service-dev.yaml`
  - `product-service-dev.yaml`
  - `order-service-dev.yaml`
  - `sky-server-dev.yaml`
- Use group: `SKY_GROUP`
- Use an empty namespace for the default public namespace (or your configured namespace id)

## 3) Start services

- Start order:
  - `mvn -pl order-service spring-boot:run`
- Start product:
  - `mvn -pl product-service spring-boot:run`
- Start user:
  - `mvn -pl user-service spring-boot:run`
- Start gateway:
  - `mvn -pl gateway-service spring-boot:run`
- Start sky-server:
  - `mvn -pl sky-server spring-boot:run`

## 4) Verify service discovery

- Open Nacos service list and confirm:
  - `gateway-service`
  - `user-service`
  - `product-service`
  - `order-service`
  - `sky-server`
- Check all instances are healthy.

## 5) Verify config center

- Modify one value in `user-service-dev.yaml` (for example logging level).
- Restart `user-service`.
- Verify updated value takes effect.

## 6) Governance check

- Confirm all dataId names follow `${serviceName}-${profile}.yaml`.
- Confirm all services use the same group and namespace convention.
