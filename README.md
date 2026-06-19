ToDoey



ToDoey is a full stack task management web application built with Java, Spring Boot, PostgreSQL, Docker, and Thymeleaf. The application allows users to create, manage, search, and track tasks through a secure web interface.



\## Live Demo



https://todoeyd424.onrender.com/login



Note: The application is hosted on Render. The first request may take a few moments if the service has been idle.





Features



\* User registration and authentication

\* Create, edit, and delete personal and work tasks

\* Search and filter tasks by title, status, priority, category, and task type

\* Track task status and priority levels

\* Generate task status reports

\* PostgreSQL database integration

\* Docker containerization

\* Responsive web interface



Technologies Used



Backend



\* Java

\* Spring Boot

\* Spring Data JPA

\* Hibernate

\* Maven



Frontend



\* HTML

\* CSS

\* Thymeleaf



Database



\* PostgreSQL



Tools



\* Git

\* Docker

\* Render



Screenshots



\## Screenshots



\### Login Page



!\[Login Page](screenshots/login.PNG)



\### Dashboard



!\[Dashboard](screenshots/dashboard.PNG)



\### Create Task



!\[Create Task](screenshots/create-task.PNG)



\### Report Page



!\[Report Page](screenshots/report.PNG)





Application Architecture



The application follows a layered architecture consisting of:



\* Presentation Layer (HTML, CSS, Thymeleaf)

\* Controller Layer (Spring MVC Controllers)

\* Service Layer (Business Logic)

\* Repository Layer (Spring Data JPA)

\* PostgreSQL Database



Local Setup



Prerequisites



\* Java 17

\* Maven

\* PostgreSQL



Clone Repository



git clone https://github.com/christian-swe/todoey.git

cd todoey



Configure Database



Create a PostgreSQL database and update the database configuration values in the application properties file.



Run Application



mvn spring-boot:run



The application will be available at:



http://localhost:8080



Project Purpose



This project was originally developed as a Software Engineering capstone project and is maintained as part of a personal software development portfolio.



Author



Christian Hyde



GitHub: https://github.com/christian-swe

