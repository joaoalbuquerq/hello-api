# hello-counter

API Spring Boot (4.2, Java 21) com um único endpoint, `GET /hello`, que conta quantas vezes
foi chamado e guarda esse total no PostgreSQL.

```json
{"mensagem":"Hello!","chamadas":3,"pod":"hello-counter-7d9f8c-abcde"}
```

- `mensagem`: vem da variável `APP_GREETING`. Mude no ConfigMap e veja a resposta mudar.
- `chamadas`: total salvo no banco. Sobrevive a restart do Pod.
- `pod`: hostname do container. No Kubernetes é o nome do Pod, então com várias réplicas
  dá para ver qual delas respondeu.

## Variáveis de ambiente

A aplicação não sabe nada de Kubernetes. Ela só lê estas variáveis
(veja `src/main/resources/application.properties`):

| Variável       | Padrão      | Onde colocar no k8s |
|----------------|-------------|---------------------|
| `APP_GREETING` | `Hello!`    | ConfigMap           |
| `LOG_LEVEL`    | `info`      | ConfigMap           |
| `DB_HOST`      | `localhost` | ConfigMap           |
| `DB_PORT`      | `5432`      | ConfigMap           |
| `DB_NAME`      | `hellodb`   | ConfigMap           |
| `DB_USER`      | `hello`     | Secret              |
| `DB_PASSWORD`  | *(nenhum)*  | Secret (obrigatória: sem ela a aplicação não sobe) |
| `SERVER_PORT`  | `8080`      | opcional            |

A tabela `hello_counter` é criada sozinha na primeira execução.

## Rodando localmente (sem Kubernetes)

```bash
docker compose up --build
```

```bash
curl localhost:8080/hello
```

Para parar e apagar o banco: `docker compose down -v`.

## Levando para o minikube

A imagem é construída na sua máquina e não está em nenhum registry. Escolha uma das opções:

```bash
docker build -t hello-counter:1.0 .
minikube image load hello-counter:1.0
```

ou construa direto dentro do Docker do minikube:

```bash
eval $(minikube docker-env)
docker build -t hello-counter:1.0 .
```

No Deployment, use `image: hello-counter:1.0` com `imagePullPolicy: IfNotPresent` (ou `Never`).
Sem isso o Kubernetes tenta baixar a imagem de um registry e o Pod fica em `ImagePullBackOff`.

Você também vai precisar de um PostgreSQL rodando no cluster (Deployment ou StatefulSet +
Service). O nome do Service dele é o que vai em `DB_HOST`.

## Endpoints úteis para probes

- `/actuator/health/liveness` → para `livenessProbe`
- `/actuator/health/readiness` → para `readinessProbe` (fica DOWN se o banco cair)

## Ideias de exercícios

1. Mude `APP_GREETING` no ConfigMap e veja que a resposta **não** muda até um
   `kubectl rollout restart deployment ...` (variáveis de ambiente só são lidas na subida).
2. Esqueça de criar o Secret e veja o Pod em `CreateContainerConfigError`.
3. Escale para 3 réplicas e chame `/hello` várias vezes: o `pod` muda, a contagem continua certa.
4. Delete o Pod da aplicação: a contagem continua. Delete o Postgres sem volume persistente: ela zera.
