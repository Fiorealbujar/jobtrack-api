# JobTrack API

API REST para seguir candidaturas de prácticas y empleo: empresas, tecnologías y ofertas, con estadísticas (tecnologías más demandadas, salario medio por tecnología, ofertas por empresa).

**Stack:** Java 21, Spring Boot 4, Spring Data JPA (Hibernate), MySQL 8.4, Maven, JUnit + Mockito + MockMvc, Docker.

## Arrancar con Docker

~~~bash
docker compose up --build -d
./scripts/seed.sh        # datos de ejemplo (BD vacía)
curl localhost:8080/api/estadisticas/resumen
~~~

Para pararlo: `docker compose down` (añade `-v` para borrar también los datos).

## Endpoints

| Recurso | Ruta |
|---|---|
| Empresas | `GET/POST /api/empresas`, `GET/PUT/DELETE /api/empresas/{id}` |
| Tecnologías | `GET/POST /api/tecnologias`, `GET/PUT/DELETE /api/tecnologias/{id}` |
| Ofertas | `GET/POST /api/ofertas` (filtros `estado`, `empresaId`), `GET/PUT/DELETE /api/ofertas/{id}` |
| Resumen | `GET /api/estadisticas/resumen` |
| Demanda de tecnologías | `GET /api/estadisticas/tecnologias/demanda?limite=5` |
| Salario medio por tecnología | `GET /api/estadisticas/tecnologias/salario` |
| Ofertas por empresa | `GET /api/estadisticas/empresas/ofertas` |

Errores: 400 (datos inválidos), 404 (no existe), 409 (duplicado o recurso en uso), con un cuerpo JSON `{estado, mensaje, errores}`.

## Desarrollo local

Requisitos: JDK 21 o superior y Docker.

~~~bash
docker run -d --name jobtrack-mysql -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=jobtrack \
  -e MYSQL_USER=jobtrack -e MYSQL_PASSWORD=jobtrack \
  -v jobtrack-data:/var/lib/mysql mysql:8.4
./mvnw spring-boot:run
~~~

## Tests

Los tests de integración usan una base separada (`jobtrack_test`) en el mismo MySQL:

~~~bash
docker exec jobtrack-mysql mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS jobtrack_test; GRANT ALL PRIVILEGES ON jobtrack_test.* TO 'jobtrack'@'%'; FLUSH PRIVILEGES;"
./mvnw test
~~~

## Decisiones de diseño

- Capas controller, service y repository; DTOs como `record`; errores centralizados en un `@RestControllerAdvice`.
- `open-in-view` desactivado: el mapeo a DTO se hace dentro de la transacción del servicio.
- `@EntityGraph` para evitar el problema N+1 al cargar ofertas con empresa y tecnologías.
- Estadísticas con JPQL (`GROUP BY`, `HAVING`), comprobadas contra SQL directo.
- Imagen Docker en dos fases (compilación y ejecución) y usuario sin privilegios.
