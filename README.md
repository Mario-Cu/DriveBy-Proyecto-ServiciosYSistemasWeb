# DriveBy

A small social network for drivers. People post what they find on the road (traffic jams, accidents, checkpoints), and everyone else votes and comments on whether it is true.

![DriveBy feed: road alerts with photo, location, author, comments and votes](docs/screenshots/feed.png)

Built by three students for the Web Services and Systems course (*Servicios y Sistemas Web*) of the Computer Engineering degree at the University of Valladolid, in 2023. It uses plain Java servlets and JSP, without a web framework. The interface is in Spanish.

## What you can do

- Post an alert with a description, a place, a type and an optional photo.
- Vote alerts up or down and discuss them in the comments.
- Earn points when other drivers upvote your alerts.
- Spend the points in the shop on avatars and profile frames, and equip them from your inventory.
- Edit your profile and look at other drivers' profiles.

| | |
|---|---|
| ![An alert with its photo, votes and comments](docs/screenshots/post.png) | ![A driver's profile with avatar, frame, points and alerts](docs/screenshots/profile.png) |
| An alert and its comments | A driver's profile |
| ![Shop with frames and animated frames priced in points](docs/screenshots/store.png) | ![Form to publish a new alert](docs/screenshots/new-post.png) |
| The points shop | Publishing an alert |

## Run it

You need a JDK (tested with version 21) and Maven.

```bash
git clone https://github.com/Mario-Cu/DriveBy-Proyecto-ServiciosYSistemasWeb.git
cd DriveBy-Proyecto-ServiciosYSistemasWeb/DriveBy
mvn package cargo:run
```

Open <http://localhost:8080/DriveBy/> and log in as `ConductorMolon78` with the password `password`. Press Ctrl+C to stop.

The command downloads Tomcat 9 and creates a Derby database with demo data, so there is nothing else to install. Each run starts again from the same data. The people, incidents and pictures in it are all made up.

To use your own Tomcat 9, copy `target/DriveBy.war` to its `webapps` folder. There the database is kept between restarts.

## How it works

It follows the MVC pattern:

```mermaid
flowchart LR
    B[Browser] -->|request| C["Servlets<br/>(Controlador)"]
    C -->|calls| M["Data classes<br/>(Modelo)"]
    M -->|JDBC, connection pool| D[(Apache Derby)]
    C -->|forwards| V[JSP pages]
    V -->|HTML| B
```

- **Controller:** one servlet per action, such as `PostServlet`, `PositiveVoteServlet` or `TransactionServlet`.
- **Model:** one class per entity and another one with its SQL, such as `Post` and `PostDB`. All queries with user input are prepared statements.
- **View:** JSP pages and handwritten CSS.
- **Database:** six tables (users, posts, comments, votes, products and transactions). Photos are stored in the database too. `DatabaseInitializer` creates everything on first start.

```
DriveBy/
├── pom.xml
└── src/main/
    ├── java/Controlador/     servlets
    ├── java/Modelo/          entities, SQL and database setup
    └── webapp/               JSP, HTML, CSS and images
        ├── META-INF/         database connection
        └── WEB-INF/          schema, demo data and pictures
docs/                         project report (in Spanish) and screenshots
```

## Limitations

This is coursework, not something to put on the internet as it is. Passwords are hashed with MD5 without a salt, user text is not escaped in the pages, and votes and deletions are plain links without CSRF protection. Password recovery and feed filters were planned but never built.

The [project report](docs/Informe_DriveBy.pdf) has the requirements, the domain model and the database diagram. Its setup steps are out of date; follow the ones above.

## Authors

- [Mario Cobreros](https://github.com/Mario-Cu)
- [Mario Danov](https://gitlab.inf.uva.es/mardano)
- [Rodrigo Alonso](https://gitlab.inf.uva.es/rodralo)
