package org.example;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;

import java.sql.*;


public class BaseTest {

    protected static WebDriver driver; // поле класса
    private static String baseAddress = "http://localhost:8080/food";
    protected static Connection connection;
    protected static Statement statement;

    @BeforeClass
    public static void setUp() {

        try{
            System.setProperty("webdriver.edge.driver",
                    "C:\\Users\\user\\Desktop\\testJava\\autotest_practice_JDBC2\\src\\test\\resources\\msedgedriver.exe");

            driver = new EdgeDriver(); // присваиваем полю класса
            driver.get(baseAddress);


            connection = DriverManager.getConnection(
                    "jdbc:h2:tcp://localhost:9092/mem:testdb",
                    "user",
                    "pass");

            statement = connection.createStatement();

            System.out.println("Подключение к базе установлено");
        }
        catch (SQLException sqlExc){
            System.err.println("Не удалось установить подключение к базе данных: " + sqlExc.getMessage());
        }
        catch(Exception e){
            System.err.println("Ошибка при инициализации теста: " + e.getMessage());
        }





    }

    @AfterClass
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
        }


        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Подключение к базе закрыто");
                }
            } catch (SQLException sqlExc) {
                System.err.println("Ошибка при закрытии подключения к базе: " + sqlExc.getMessage());
            }
        }
    }
}

