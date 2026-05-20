package railwaytransportation.railwaytransportation.repository;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.repInterface.IClientRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository implements IClientRepository {
    // метод для отримання всіх клієнтів
    public List<ClientEntity> getAll(Connection connection)
            throws RailwayTransportationException {
        List<ClientEntity> clients = new ArrayList<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // збираємо всіх клієнтів
        String sql = "SELECT * FROM Client";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                ClientEntity client = new ClientEntity();
                client.setId(rs.getInt("id"));
                client.setName(rs.getString("name"));
                client.setEmail(rs.getString("email"));
                client.setPhone(rs.getString("phone"));
                clients.add(client);
            }
            return clients;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для створення нового клієнта
    public ClientEntity add(Connection connection, ClientEntity client)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // створюємо в таблиці клієнтів новий запис
        String sql = "INSERT INTO Client (name, email, phone) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setString(1, client.getName());
            pstmt.setString(2, client.getEmail());
            pstmt.setString(3, client.getPhone());

            // виконуємо запит та вводимо в об'єкт-сутність згенерований id
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                client.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close(); // закриваємо потік
            return client; // повертаємо створеного клієнта

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}