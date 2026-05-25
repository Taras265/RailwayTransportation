A desktop application designed for managing and organizing railway transportation logistics. This project was developed as a university course project for the 4th semester.
The program addresses the next business process problems:
- contract management;
- transportation planning;
- efficiency analysis.

Before writing the code, was created Use Case Diagram to define the boundaries for each user role.

<img width="695" height="546" alt="изображение" src="https://github.com/user-attachments/assets/6e0c8f38-57da-4da6-bde7-d1ba6d496fe3" />

The system supports 5 distinct user roles, each with specific privileges:
- admin (manages user registration and CRUD operations for rolling stocks and stations);
- contract manager (manages clients and creating, modification of contracts);
- logist (plans transportation (includes wastes (expense) manages));
- transportation operator (validates transportations execution);
- analyst (generates reports to estimate organization efficiency).

The application is built using JavaFX for the desktop GUI. The architecture adheres to clean code principles, using the MVC (Model-View-Controller) and Repository design patterns.
In the project, UI Controllers (from JavaFX) are responsible strictly for UI rendering, handling user inputs, and button click events. They delegate all business operations to the Manager layer.
Managers contains the applications core business logic. They process data received from controllers and communicate with the database by using the Repository classes.
Repositories classes are encapsulate database SQL queries. This isolates data persistence logic and prevents other layers from being overloaded with query code.

To ensure the reliability of the business logic, were written unit tests for the Manager classes. To isolate the business data during testing, were introduced "fake" repositories (stubs). Both types of repository classes implement the same interface.

This project is using PostgreSQL database. The next schema shows the tables with their pk and fk for this project.

<img width="873" height="794" alt="изображение" src="https://github.com/user-attachments/assets/7c39dc51-1e69-4978-a1e4-41210fe44633" />
