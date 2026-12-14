package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Amount;
import model.Employee;
import model.Product;

public class DaoImplJDBC implements Dao {
	Connection connection;

	@Override
	public void connect() {
		// Define connection parameters
		String url = "jdbc:mysql://localhost:3306/shop";
		String user = "root";
		String pass = "";
		try {
			this.connection = DriverManager.getConnection(url, user, pass);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void disconnect() {
		// TODO Auto-generated method stub
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
	}

	@Override
	public Employee getEmployee(int employeeId, String password) {
		Employee employee = null;
		String query = "select * from employee where employeeId= ? and password = ? ";
		
		try (PreparedStatement ps = connection.prepareStatement(query)) { 
    		ps.setInt(1,employeeId);
    	  	ps.setString(2,password);
    	  	//System.out.println(ps.toString());
            try (ResultSet rs = ps.executeQuery()) {
            	if (rs.next()) {
            		employee = new Employee(rs.getInt(1), rs.getString(2), rs.getString(3));
            	}
            }
        } catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
    	return employee;
	}
	
@Override
public List<Product> getInventory() {
    List<Product> inventory = new ArrayList<>();
    String query = "SELECT * FROM inventory";

try (Statement st = connection.createStatement();
     ResultSet rs = st.executeQuery(query)) {

        while (rs.next()) {
            Product product = new Product(
                rs.getString("name"),
                new Amount(rs.getDouble("wholesalePrice")),
                rs.getBoolean("available"),
                rs.getInt("stock")
            );

            product.setId(rs.getInt("id"));
            inventory.add(product);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return inventory;
}

@Override
public boolean writeInventory(ArrayList<Product> inventory) {
    String query = "INSERT INTO historical_inventory "
            + "(id_product, name, wholesalePrice, available, stock) "
            + "VALUES (?, ?, ?, ?, ?)";

    try (PreparedStatement ps = connection.prepareStatement(query)) {

        for (Product product : inventory) {
            ps.setInt(1, product.getId());
            ps.setString(2, product.getName());
            ps.setDouble(3, product.getWholesalerPrice().getValue());
            ps.setBoolean(4, product.isAvailable());
            ps.setInt(5, product.getStock());

            ps.addBatch();
        }

        ps.executeBatch();
        return true;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

@Override
public void addProduct(Product product) {
	System.out.println("Conexión: " + connection);
    String query = "INSERT INTO inventory (name, wholesalePrice, available, stock) "
            + "VALUES (?, ?, ?, ?)";

    try (PreparedStatement ps = connection.prepareStatement(query)) {
        ps.setString(1, product.getName());
        ps.setDouble(2, product.getWholesalerPrice().getValue());
        ps.setBoolean(3, product.isAvailable());
        ps.setInt(4, product.getStock());

        ps.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

@Override
public void updateProduct(Product product) {
    String query = "UPDATE inventory SET stock = ?, available = ? WHERE id = ?";

    try (PreparedStatement ps = connection.prepareStatement(query)) {
        ps.setInt(1, product.getStock());
        ps.setBoolean(2, product.isAvailable());
        ps.setInt(3, product.getId());

        ps.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

@Override
public void deleteProduct(int productId) {
    String query = "DELETE FROM inventory WHERE id = ?";

    try (PreparedStatement ps = connection.prepareStatement(query)) {
        ps.setInt(1, productId);
        ps.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

}
