package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.entity.WasteEntity;
import railwaytransportation.railwaytransportation.enums.WasteType;
import railwaytransportation.railwaytransportation.repInterface.IWasteRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WasteRepository implements IWasteRepository {
    // метод для додавання витрати
    public WasteEntity add(Connection conn, WasteEntity waste) throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "INSERT INTO Waste (waste_type, amount, transportation_plan_id) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setObject(1, waste.getWasteType().name(), java.sql.Types.OTHER);
            pstmt.setDouble(2, waste.getAmount());
            pstmt.setInt(3, waste.getTransportationPlan().getId());

            // виконуємо запит та отримуємо згенерований id
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                waste.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close();
            return waste; // повертаємо створену витрату
            
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування витрати
    public void update(Connection conn, WasteEntity waste) throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "UPDATE Waste SET waste_type=?, amount=?, transportation_plan_id=? WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // заповнюємо дані через допоміжний метод
            pstmt.setObject(1, waste.getWasteType().name(), java.sql.Types.OTHER);
            pstmt.setDouble(2, waste.getAmount());
            pstmt.setInt(3, waste.getTransportationPlan().getId());
            pstmt.setInt(4, waste.getId());
            // виконуємо запит
            pstmt.executeUpdate();
            
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрації витрат (приймає об'єкт-сутність)
    public List<WasteEntity> getFiltered(Connection conn, WasteEntity filter)
            throws RailwayTransportationException {
        List<WasteEntity> wastes = new ArrayList<>();

        // пишемо запит до бази даних
        StringBuilder sql = new StringBuilder(
                "SELECT w.*, tp.contract_id " +
                        "FROM Waste w " +
                        "JOIN TransportationPlan tp ON w.transportation_plan_id = tp.id " +
                        "WHERE 1=1"
        );
        
        // перевіряємо, за якими полями фільтрувати треба, а за якими - ні
        if (filter != null) {
            if (filter.getWasteType() != null) {
                sql.append(" AND w.waste_type = '").append(filter.getWasteType().name()).append("'");
            }
            if (filter.getTransportationPlan() != null && filter.getTransportationPlan().getId() > 0) {
                sql.append(" AND w.transportation_plan_id = ").append(
                        filter.getTransportationPlan().getId()
                );
            }
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                // зчитуємо результат виконання запиту та додаємо до списку
                WasteEntity w = new WasteEntity();
                w.setId(rs.getInt("id"));
                w.setWasteType(WasteType.valueOf(rs.getString("waste_type")));
                w.setAmount(rs.getDouble("amount"));
                TransportationPlanEntity p = new TransportationPlanEntity();
                p.setId(rs.getInt("transportation_plan_id"));
                railwaytransportation.railwaytransportation.entity.ContractEntity c =
                        new railwaytransportation.railwaytransportation.entity.ContractEntity();
                c.setId(rs.getInt("contract_id"));
                p.setContract(c);
                w.setTransportationPlan(p);

                wastes.add(w);
            }
            return wastes;
            
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
