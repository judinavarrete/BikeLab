# BikeLab — Gestión de servicios de taxi

**Dominio:** Administración de una empresa de taxis  
**Tecnologías:** Java 21, JavaFX 21, MySQL 8 y JDBC

## Funcionalidades

- Registrar, editar, eliminar y buscar taxis de la flota.
- Registrar y administrar servicios con taxi, conductor, punto de recogida, destino, fecha, distancia y cantidad de pasajeros.
- Validar que la cantidad de pasajeros no exceda la capacidad del taxi asignado.
- Calcular el costo de cada servicio como `distancia en km × tarifa por km`.
- Consultar el detalle y los ingresos totales de los servicios.

## Organización

```text
cl.duoc.bikelab
├── model/       Entidades Taxi y Viaje, reglas de validación y tarifas
├── dao/         Interfaces y acceso MySQL para taxis y servicios
├── repository/  Coordinación de datos y reglas de negocio
├── conexion/    Conexión JDBC a MySQL
└── controller/  Controladores JavaFX
src/main/resources/cl/duoc/bikelab/view/
               Vistas FXML y estilos CSS
```

`Viaje` representa un servicio individual asociado a un `Taxi`. La tarifa se calcula usando la distancia y el precio por kilómetro indicado para ese servicio; el número de pasajeros se valida contra la capacidad del taxi. El acceso a datos se realiza con `PreparedStatement`.

## Base de datos

El esquema contiene dos tablas relacionadas:

- `taxi`: patente, modelo, capacidad de pasajeros y conductor.
- `viaje`: taxi asignado, origen, destino, fecha, distancia, tarifa por kilómetro y pasajeros.

## Ejecución

1. Inicia MySQL.
2. Ejecuta `scripts/bikelab_mysql.sql` en MySQL Workbench o HeidiSQL. El script crea `bikelab` y sus tablas si faltan, sin borrar los datos existentes. Puedes volver a ejecutarlo con seguridad.
3. Ejecuta desde la carpeta del proyecto:

   ```bash
   mvn clean javafx:run
   ```

4. Si la conexión predeterminada (`localhost:3306`, usuario `root`, base `bikelab`) falla, la aplicación
   solicitará host, puerto, base de datos, usuario y contraseña en una ventana. La contraseña no se guarda.
   También se pueden definir `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DATABASE`, `MYSQL_USER` y `MYSQL_PASSWORD`
   como variables de entorno antes de ejecutar.

Si aparece `Table 'bikelab.taxi' doesn't exist`, ejecuta `scripts/bikelab_mysql.sql` en Workbench o HeidiSQL
conectado al mismo servidor MySQL que usa la aplicación y vuelve a iniciar la app.
