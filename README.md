# Parking Lot

Java 25 / Jakarta EE 11 application, built with Gradle and packaged as a WAR.

## Build

Set `JAVA_HOME` to a JDK 25 installation, then run:

```powershell
.\gradlew.bat clean build
```

The deployable archive is `build/libs/ParkingLot-1.0-SNAPSHOT.war`.

## Run on an application server

1. Use a full Jakarta EE 11 application server compatible with Java 25. A standalone servlet container does not supply the EJB and JPA services this application uses.
2. Configure a JDBC connection pool with the driver, database URL and credentials for your local database.
3. Register a JTA datasource named `jdbc/ParkingLotResource` that uses that pool. This name must match `src/main/resources/META-INF/persistence.xml`.
4. Deploy the WAR and open `/ParkingLot-1.0-SNAPSHOT/Cars` (or `/Cars` under the context root configured by your server).

The persistence configuration uses EclipseLink's `create-or-extend-tables` option for the laboratory database. With EclipseLink it creates missing tables and adds missing columns; it does not request dropping existing tables. See the [EclipseLink documentation](https://eclipse.dev/eclipselink/documentation/4.0/jpa/extensions/jpa-extensions.html). If the server uses another JPA provider, configure schema generation for that provider before deployment.

## Current functionality

- Home and About pages with a shared navigation menu and template.
- `User` and `Cars` JPA entities, linked through the car owner.
- `/Cars` reads cars through the `CarsBean` EJB and passes `CarDto` objects to the JSP.
- The table displays license plates, parking spots and owner names; an empty database displays `No cars registered.`
- `/Users` reads users through the `UsersBean` EJB and displays only usernames and email addresses using `UserDto` objects. Passwords are excluded from the DTO and the page.
- Both EJBs log their read calls, convert entities through private DTO mapping methods and wrap failures in `EJBException`.

## Verify after redeployment

Redeploy `build/libs/ParkingLot-1.0-SNAPSHOT.war` using the existing GlassFish connection pool and datasource. No database reset or seed script is needed.

1. Open `<application-context>/Cars`: the existing test cars `SB01ABC` and `SB02ABC` should appear with their parking spots and linked owners.
2. Open `<application-context>/Users`: `admin` should appear with the email stored in the database, without a password column.
3. Navigate between Cars and Users in the menu and verify that the current page is highlighted.
4. Check the GlassFish server log for `findAllCars` and `findAllUsers` when the corresponding pages are requested.

Car creation, editing and bulk deletion are implemented; see [Laboratory 5 verification](LABORATOR_5_STATUS.md). The free parking count remains the laboratory placeholder `10`; the CRUD laboratory does not define a parking capacity. Login is not implemented. To display records, the database needs users and cars linked by `owner_id`.
