package org.example;

import org.junit.Assert;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.sql.ResultSet;
import java.sql.SQLException;


public class AddProductToListTest extends BaseTest {
    //для проверки создания записи
    int beginId;

    //поиск последнего добавленного объекта
    String querySelectLastId = "SELECT MAX(FOOD_ID) AS MAXID FROM FOOD";

    //для проверки создания таблицы
    boolean tableExist = false;

    //создание тестовой таблицы для удаления
    String queryCreateTable = "CREATE TABLE test_table (\n" +
            "    id INT\n" +
            ");";

    //поиск тестовой таблицы
    String queryCheckTable = "SELECT COUNT(*) AS cnt\n" +
            "FROM INFORMATION_SCHEMA.TABLES\n" +
            "WHERE TABLE_SCHEMA = 'PUBLIC'\n" +
            "  AND TABLE_NAME = 'test_table';\n";

    //метод для ожидания
    public void sleep(int timeOfSleep){
        try {
            Thread.sleep(timeOfSleep);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    //метод для возврата номера последнего найденного элемента
    public int getLastId(){
        int id = 0;

        try (ResultSet resultSet = statement.executeQuery(querySelectLastId)) {
            if (resultSet.next()) {
                id = resultSet.getInt("MAXID");
            }
            return id;

        } catch (SQLException sqlExc) {
            System.err.println("Не удалось получить данные о последнем ID: " + sqlExc.getMessage());
            return id;
        }
    }

    //нажать кнопку "добавить" для открытия окна добавления
    public void buttonAdd(){
        WebElement buttonAdd = driver.findElement(By.xpath("//button[text()='Добавить']"));
        buttonAdd.click();
        sleep(500);
    }

    //нажать кнопку "соханить" для создания записи в бд
    public void buttonSave(){
        WebElement buttonSave = driver.findElement(By.xpath("//button[text()='Сохранить']"));
        buttonSave.click();
        sleep(500);
    }

    //ввод тестовых данных
    public void dataInput(WebDriver driver, String name, boolean exotic, String type) {
        WebElement inputName = driver.findElement(By.xpath("//input[@placeholder='Наименование']"));
        WebElement checkBoxExotic = driver.findElement(By.xpath("//input[@name='exotic']"));
        WebElement selectElement = driver.findElement(By.xpath("//select[@id='type']"));
        Select select = new Select(selectElement);

        //вводим название
        inputName.clear();
        inputName.sendKeys(name);

        //проверяем что чек бокс не отмечен
        if (exotic) {
            if (!checkBoxExotic.isSelected()) {
                checkBoxExotic.click();
            }
        }
        else {
            if (checkBoxExotic.isSelected()) {
            checkBoxExotic.click();
            }
        }

        //выбираем тип "овощ"
        select.selectByVisibleText(type);
    }

    //проверка открыто ли диалоговое окно заполение данных, если нет - открывает
    public void dialogFormCheck(){
        WebElement dialog = driver.findElement(By.id("editModal"));

        if (!dialog.isDisplayed()) {
            // если не отображается -> нажимаем кнопку "Добавить"
            buttonAdd();
        }
    }

    @Test
    public void testWithoutDataInput() {
        //получаем номер последнего элемента до попытки внести данные
        beginId = getLastId();

        //вносим данные
        dialogFormCheck();
        buttonSave();

        //проверяем изменился ли максимальный id
        Assert.assertEquals(beginId, getLastId());
    }


    @Test
    public void withSpaceSymbInNameTest() {
        beginId = getLastId();

        dialogFormCheck();

        dataInput(driver, " ", false, "Овощ");
        buttonSave();

        Assert.assertEquals(beginId, getLastId());
    }


    @Test
    public void withCorrectDataTest() {
        beginId = getLastId();

        dialogFormCheck();

        dataInput(driver, "Клубничка", false, "Фрукт");
        buttonSave();

        Assert.assertNotEquals(beginId, getLastId());
    }


    @Test
    public void withDubleDataTest() {
        dialogFormCheck();

        //для проверки дублирующихся названий вносим данные 2 раза
        dataInput(driver, "Малинки", false, "Фрукт");
        buttonSave();
        beginId = getLastId();

        dialogFormCheck();
        dataInput(driver, "Малинки", false, "Фрукт");
        buttonSave();

        Assert.assertEquals(beginId, getLastId());
    }


    @Test
    public void withActiveExoticTest() {
        beginId = getLastId();

        dialogFormCheck();

        dataInput(driver, "Радужная капуста", true, "Овощ");
        buttonSave();

        Assert.assertNotEquals(beginId, getLastId());
    }


    @Test
    public void sqlDropTableInjectionTest() {
        // создаём пустую таблицу для удаления
        try{
            statement.executeUpdate(queryCreateTable);
            tableExist = true;
            System.out.println("Таблица создана");
        } catch (SQLException sqlExc) {
            System.err.println("Не удалось создать таблицу: " + sqlExc.getMessage());
        }

        dialogFormCheck();

        dataInput(driver, "вишенка', 'FRUIT', false); DROP TABLE test_table; --", false, "Фрукт");
        buttonSave();

        //проверка существования таблицы
        try(ResultSet resultSet = statement.executeQuery(queryCheckTable)) {
            if (resultSet.next()) {
                tableExist = resultSet.getInt("cnt") > 0;;
            }
        } catch (SQLException sqlExc) {
            System.err.println("Возникла ошибка при поиске таблицы: " + sqlExc.getMessage());
        }

        //удаляем, если таблица не была удалена инъекцией,
       if (tableExist){
            try{
                statement.executeUpdate("DROP TABLE test_table");
                System.out.println("Таблица удалена");
            } catch (SQLException sqlExc) {
                System.err.println("Возникла ошибка при удалении таблицы: " + sqlExc.getMessage());
            }
        }

       //проверяем что таблица существует (tableExist == true)
        Assert.assertTrue("Таблица не существует!", tableExist);
    }

}
