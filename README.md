# RAF Event Booker
 
A web platform for publishing and browsing events. It has two parts: a management system (EMS) for event creators and admins, and a public site where anyone can browse events without logging in.
 
Built as a project for the university course *Web Programming*.
 
## Features
 
**Management system (login required)**
- Event creators can manage categories and events (create, edit, delete) and search through events
- Admins can do everything event creators can, and also manage users (add, edit, activate or deactivate)
 
**Public site**
- Browse the newest events, the most visited events, events by category, and search by title or description
- Event details with tags, comments, and likes/dislikes
 
## Tech Stack

- **Frontend:** React, Vite, React Router, React Bootstrap
- **Backend:** Java, JAX-RS, Maven
- **Database:** MySQL
  
## Possible Improvements

The project could be extended by finishing the features that were not completed during the course, such as the RSVP system with capacity limits and likes/dislikes for events and comments. Other improvements could include replacing the plain JDBC data access with an ORM like Hibernate, and adding more thorough input validation.
