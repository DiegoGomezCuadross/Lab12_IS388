# Laboratorio 12 - IS-388

Este paquete contiene una implementacion de referencia para las dos actividades de la pagina 27 de la Guia de Laboratorio 12.

## 1. Contenido

- `postman/Lab12_Bearer_QA.postman_collection.json`: login, GET protegido y POST protegido.
- `postman/QA_DummyJSON.postman_environment.json`: variables del entorno QA.
- `testcontainers-demo/`: proyecto Maven con prueba de integracion sobre PostgreSQL 17 efimero.
- `.github/workflows/ci.yml`: pipeline que ejecuta Newman y Testcontainers en dos trabajos.

## 2. Ejecutar Postman

1. Abrir Postman.
2. Importar los dos archivos JSON de la carpeta `postman`.
3. Seleccionar el entorno `QA - DummyJSON`.
4. Abrir la coleccion `Laboratorio 12 - Pruebas Bearer QA`.
5. Ejecutar las peticiones en orden con **Run**.
6. Verificar que el login guarde `accessToken` y que el GET y POST usen `Bearer {{accessToken}}`.

Credenciales de demostracion publicadas por DummyJSON: `emilys` / `emilyspass`. No usar estas credenciales en una aplicacion real.

## 3. Ejecutar Newman localmente

Requisitos: Node.js y npm instalados.

```bash
npm install -g newman
newman --version
newman run postman/Lab12_Bearer_QA.postman_collection.json -e postman/QA_DummyJSON.postman_environment.json
```

Para exportar un reporte HTML:

```bash
npm install -g newman-reporter-htmlextra
newman run postman/Lab12_Bearer_QA.postman_collection.json -e postman/QA_DummyJSON.postman_environment.json -r htmlextra
```

El reporte se genera en la carpeta `newman/`.

## 4. Ejecutar Testcontainers localmente

Requisitos: JDK 25, Maven y Docker Desktop iniciado.

```bash
mvn -f testcontainers-demo/pom.xml test
```

Testcontainers descarga y arranca `postgres:17-alpine`, ejecuta la prueba de insercion y consulta y elimina el contenedor al terminar.

## 5. Activar GitHub Actions

1. Crear un repositorio GitHub.
2. Copiar el contenido de esta carpeta a la raiz del repositorio.
3. Confirmar que `.github/workflows/ci.yml` se encuentre exactamente en esa ruta.
4. Hacer commit y push a la rama `main`.
5. Abrir la pestana **Actions** del repositorio.
6. Revisar los trabajos `Pruebas API con Newman` y `Prueba de integracion con PostgreSQL y Testcontainers`.
7. Descargar los artefactos `reporte-newman` y `resultados-testcontainers` cuando finalice el workflow.

Los dos trabajos se ejecutan de forma independiente. Si cualquiera falla, el workflow queda marcado como fallido.

## 6. Nota sobre la API de demostracion

DummyJSON es una API de pruebas. Sus operaciones de alta devuelven una respuesta simulada y no guardan cambios permanentes en el servidor. El objetivo es validar autenticacion, estructura HTTP/JSON y automatizacion, no procesar datos reales.
