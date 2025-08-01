package ru.synergy.db;

import java.sql.*;

public class JDBCExample {
    public static void main(String[] args) {
        try {
            dBConnection();
            create();
            insertOrganization("Дружба народов", "Юр.лицо",
                    "Россия", "Москва", "132");
            insertOrganization("ИП Иванов Иван Иванович", "Физ.лицо",
                    "Россия", "Симферополь", "321");
            insertOrganization("Махеев", "Юр.лицо",
                    "Россия", "Ялта", "123");
            insertContract(1, 100.22f);
            insertContract(1, 33.8f);
            insertContract(2, 27.5f);
            insertContract(3, 10f);
            insertContract(3, 5.33f);
            select1();
            select2();
            select3();
            drop();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static Connection connection;
    public static PreparedStatement statement;
    public static void dBConnection() throws SQLException {
        connection= DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/postgres",
                "admin",
                "12345"
        );
    }
    public static void create() throws SQLException {
        statement = connection.prepareStatement("""
                    CREATE TABLE organizations(
                    id serial primary key,
                    name varchar(30) NOT NULL,
                    type varchar(20),
                    country varchar(20),
                    address varchar(50),
                    telephone varchar(15));
                    CREATE TABLE contracts(
                    id serial primary key,
                    organization SMALLINT REFERENCES organizations(id) NOT NULL,
                    amount NUMERIC(10,2));
                    """);
        statement.executeUpdate();
    }
    public static void insertOrganization(String name, String type, String country,
                                          String address, String telephone) throws SQLException {
        statement = connection.prepareStatement("""
                    INSERT INTO organizations(name, type, country, address, telephone) VALUES
                    (?, ?, ?, ?, ?);
                    """);
        statement.setString(1, name);
        statement.setString(2, type);
        statement.setString(3, country);
        statement.setString(4, address);
        statement.setString(5, telephone);
        statement.executeUpdate();
    }
    public static void insertContract(int organization, float amount) throws SQLException {
        statement = connection.prepareStatement("INSERT INTO contracts(organization, amount) VALUES (?, ?)");
        statement.setInt(1, organization);
        statement.setFloat(2, amount);
        statement.executeUpdate();
    }
    public static void select1() throws SQLException{
        statement=connection.prepareStatement("SELECT COUNT(*) FROM organizations;");
        ResultSet resultSet=statement.executeQuery();
        resultSet.next();
        System.out.println("\nЗапрос номер 1:");
        System.out.println("organizations "+resultSet.getString(1));
    }
    public static void select2() throws SQLException{
        statement=connection.prepareStatement("""
                select organizations.type, count(DISTINCT organizations.id) count,
                array_agg(distinct organizations.name) organizations, sum(contracts.amount) amount
                from organizations join contracts on (organizations.id=contracts.organization)
                group by organizations.type
                order by organizations.type;
                """);
        ResultSet resultSet=statement.executeQuery();
        System.out.println("\nЗапрос номер 2:");
        System.out.println("type | count | name | amount ");
        while (resultSet.next()){
            System.out.printf("%s | %s | %s | %s \n",
                    resultSet.getString(1),
                    resultSet.getString(2),
                    resultSet.getString(3),
                    resultSet.getString(4)
            );
        }
    }
    public static void select3() throws SQLException{
        statement=connection.prepareStatement("SELECT * FROM organizations;");
        ResultSet resultSet=statement.executeQuery();
        System.out.println("\nЗапрос номер 3:");
        System.out.println("id | name | type | country | address | telephone");
        while (resultSet.next()){
            System.out.printf("%s | %s | %s | %s | %s | %s \n",
                    resultSet.getString(1),
                    resultSet.getString(2),
                    resultSet.getString(3),
                    resultSet.getString(4),
                    resultSet.getString(5),
                    resultSet.getString(6)
            );
        }
    }
    public static void drop() throws SQLException {
        statement = connection.prepareStatement("""
                    DROP TABLE contracts;
                    DROP TABLE organizations;
                    """);
        statement.executeUpdate();
    }
}