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

Car creation, editing and bulk deletion are implemented. The free parking count uses a laboratory capacity of 10. To display records, the database needs users and cars linked by `owner_id`.

## Authentication and authorization laboratory (steps 3–7)

FORM authentication uses `jdbcRealmParkingLot`. Password validation belongs to GlassFish; the form posts `j_username` and `j_password` to `j_security_check`. The Login menu points to `/Authenticate`, a protected endpoint accepting any authenticated account, which gives the container a saved request before showing `/Login`. A direct `/Login` visit starts the same flow. `/LoginError` handles both GET and POST because GlassFish forwards a failed authentication POST to the error servlet. `/Logout` logs out the container identity, invalidates an existing session and redirects home.

| Route | Read/default constraint | POST constraint |
| --- | --- | --- |
| `/Cars` | READ_CARS | WRITE_CARS |
| `/Users` | READ_USERS | WRITE_USERS (no POST operation implemented) |
| `/AddCar`, `/EditCar` | WRITE_CARS | WRITE_CARS |
| `/AddUser` | WRITE_USERS | WRITE_USERS |

The menu checks READ roles. Car creation, editing, deletion and selection controls check WRITE_CARS. Add User checks WRITE_USERS. Servlet constraints also enforce access for direct requests. `glassfish-web.xml` explicitly maps each role to the JDBC group with the same name; see the [GlassFish deployment descriptor reference](https://glassfish.org/docs/latest/application-deployment-guide.html).

`UsersBean.createUser` validates required fields, duplicate usernames and the four allowed groups. It persists the user and distinct memberships in one REQUIRED transaction, including an empty selection. `PasswordBean` hashes the exact UTF-8 password bytes with SHA-256 and stores lowercase Hex. Passwords are neither logged nor repopulated in forms. READ_USERS accounts return to `/Users`; WRITE_USERS-only accounts return to `/AddUser` with a success message. The latter can also reach Add User from the menu.

`UserGroup` maps to `usergroups`, explicitly uses `USERNAME` / `USERGROUP`, and uses `GenerationType.IDENTITY` for the confirmed MySQL BIGINT auto_increment ID.

### Local realm setup still required

On 2026-12-02, `asadmin list-auth-realms` on the running GlassFish 8.0.5 `domain1` returned only `admin-realm`, `file` and `certificate`. **jdbcRealmParkingLot is missing.** The server log showed fallback to file authentication. No realm configuration, account passwords or database group assignments were changed during verification.

In the local GlassFish console (`http://localhost:4848`), configure/check `server-config` → Security → Realms → `jdbcRealmParkingLot`, class `com.sun.enterprise.security.auth.realm.jdbc.JDBCRealm`, with these properties:

| Property | Value |
| --- | --- |
| jaas-context | jdbcRealm |
| datasource-jndi | jdbc/ParkingLotResource |
| user-table | users |
| user-name-column | username |
| password-column | password |
| group-table | usergroups |
| group-table-user-name-column | USERNAME |
| group-name-column | USERGROUP |
| digest-algorithm | SHA-256 |
| encoding | Hex |
| charset | UTF-8 |

These are realm properties, separate from the realm name; see the [GlassFish realm reference](https://eclipse-ee4j.github.io/glassfish/docs/latest/reference-manual.pdf). Restart/redeploy as required by the console. An existing account must already contain a matching hash. Do not silently replace its password. Optional, manually reviewed group data for an existing laboratory admin is provided separately in [sql/lab-admin-groups.sql](sql/lab-admin-groups.sql); it was **not executed** and does not change passwords or create an account.

### Verification performed

- `gradlew.bat clean build`: successful. The 11 temporary JUnit checks passed before the test files and dependencies were removed at the owner's request. They covered UTF-8 SHA-256 vectors, allowed/forged/empty groups, duplicate users, hashing and membership persistence, transaction declarations, servlet role constraints, generated IDs, redirects, FORM error dispatch and logout order. Persistence and servlet dependencies were test doubles; these do not prove database rollback or live role enforcement. The final repository contains no automated tests.
- Redeployed the WAR on the existing local GlassFish application and precompiled all JSPs successfully (`deploy --force=true --precompilejsp=true`).
- 16 live HTTP checks passed: anonymous GETs to Cars, Users, AddCar, EditCar, AddUser, Authenticate and Login display the FORM; anonymous POSTs to Cars, Users, AddCar, EditCar and AddUser are intercepted by authentication; failed logins starting at Cars, Authenticate and Login display the generic error and retry form; anonymous Logout redirects home. Visitor menus hide Cars/Users and show Login.
- A repeated EclipseLink schema-extension warning about the existing `FK_cars_owner_id` constraint appeared during redeploy; deployment still succeeded. No unrelated schema changes were made to address it.

### Verification remaining after configuring the JDBC realm

1. Start at `/Cars`, log in with a valid JDBC account and confirm the saved request resumes. Repeat via the Login menu and directly via `/Login`. Retry a wrong password, then a correct password in the same session.
2. With only READ_CARS, verify Cars is visible and Add/Edit/Delete/checkboxes are absent. POST `/Cars` and GET/POST `/AddCar` and `/EditCar` must return 403. `/Users` and `/AddUser` must also return 403.
3. Check READ_USERS and WRITE_CARS independently, plus a full laboratory admin; verify each menu item and direct route follows the table above.
4. With WRITE_USERS, create users with multiple groups and with no groups. Check the stored hash (not plaintext), membership rows and generated IDs in MySQL. Submit an unknown `user_groups` value and verify HTTP 400 and no inserted user. Verify a duplicate username is rejected.
5. With only WRITE_USERS, create a user and confirm redirection to Add User with the success message, without requiring READ_USERS. A READ_USERS-only account must see no Add User button and receive 403 at GET/POST `/AddUser`.
6. Log out from an authenticated session; the menu must return to Login, and another protected request must prompt for authentication. Check transaction rollback against MySQL if any membership insert fails.

Successful JDBC login, authenticated logout, live 403 responses, authenticated JSP controls and actual multi-group user creation were not tested: the realm is absent and no usable laboratory credentials were supplied. No database accounts or permissions were modified to work around that prerequisite.
