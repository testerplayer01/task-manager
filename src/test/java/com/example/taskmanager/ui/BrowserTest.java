package com.example.taskmanager.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BrowserTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();

        options.setBinary(
                "C:\\Users\\danik\\AppData\\Local\\Yandex\\YandexBrowser\\Application\\browser.exe"
        );

        driver = new ChromeDriver(options);
        driver.get("http://127.0.0.1:8000/");

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test // Проверка открытия нужной страницы
    void shouldOpenTaskManagerPage() {
        String actualUrl = driver.getCurrentUrl();

        assertEquals("http://127.0.0.1:8000/", actualUrl);
    }

    @Test // Проверка отображения задач и создания новой задачи
    void shouldFindTaskNames() {

        // 1. Ожидаем появления конкретной задачи
        By learnTaskLocator = By.xpath(
                "//*[contains(@class, 'task-name') and normalize-space(.)='Learn REST Assured']"
        );

        wait.until(ExpectedConditions.visibilityOfElementLocated(learnTaskLocator));

        WebElement task = driver.findElement(learnTaskLocator);

        assertEquals("Learn REST Assured", task.getText());

        // 2. Получаем список задач
        List<WebElement> taskNames = driver.findElements(
                By.cssSelector(".task-name")
        );

        int count = taskNames.size();

        System.out.println("Найдено " + count + " задач");

        assertTrue(count > 0, "Список задач пуст");

        // 3. Проверяем конкретную задачу
        task = driver.findElement(learnTaskLocator);

        System.out.println(task.getText());

        assertEquals("Learn REST Assured", task.getText());

        // 4. Проверяем поиск
        WebElement search = driver.findElement(By.id("searchInput"));

        search.sendKeys("Learn REST Assured");

        wait.until(ExpectedConditions.visibilityOfElementLocated(learnTaskLocator));

        List<WebElement> filteredTasks = driver.findElements(
                By.cssSelector(".task-name")
        );

        int visibleCount = 0;

        for (WebElement element : filteredTasks) {
            if (element.isDisplayed()) {
                visibleCount++;
            }

            System.out.println("TEXT: " + element.getText());
            System.out.println("DISPLAYED: " + element.isDisplayed());
        }

        assertEquals(1, visibleCount);
        assertEquals("Learn REST Assured", search.getAttribute("value"));

        // 5. Открываем форму создания задачи
        WebElement addTaskButton = driver.findElement(By.id("addTask"));

        addTaskButton.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("taskForm")
        ));

        // 6. Заполняем название
        WebElement addTask = driver.findElement(By.id("taskInput"));

        assertTrue(addTask.isDisplayed());

        addTask.sendKeys("Selenium automation task");

        // 7. Заполняем описание
        WebElement taskDescription = driver.findElement(
                By.id("taskDescription")
        );

        assertTrue(taskDescription.isDisplayed());

        taskDescription.sendKeys("Created using Selenium WebDriver");

        assertEquals(
                "Created using Selenium WebDriver",
                taskDescription.getAttribute("value")
        );

        assertEquals(
                "Selenium automation task",
                addTask.getAttribute("value")
        );

        // 8. Выбираем приоритет
        WebElement priorityElement = driver.findElement(
                By.id("taskPriority")
        );

        Select priority = new Select(priorityElement);

        priority.selectByValue("high");

        assertEquals(
                "high",
                priority.getFirstSelectedOption().getAttribute("value")
        );

        // 9. Выбираем категорию
        WebElement categoryElement = driver.findElement(
                By.id("taskCategory")
        );

        Select category = new Select(categoryElement);

        category.selectByValue("work");

        assertEquals(
                "work",
                category.getFirstSelectedOption().getAttribute("value")
        );

        // 10. Устанавливаем дату и время
        WebElement timeElement = driver.findElement(By.id("taskDue"));

        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript(
                "arguments[0].value = '2026-12-25T18:30';" +
                        "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));" +
                        "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                timeElement
        );

        assertEquals(
                "2026-12-25T18:30",
                timeElement.getAttribute("value")
        );

        // 11. Сохраняем задачу
        WebElement saveButton = driver.findElement(
                By.cssSelector("#taskForm button[type='submit']")
        );

        assertTrue(saveButton.isDisplayed());

        saveButton.click();

        // 12. Сбрасываем поисковый фильтр
        WebElement searchInput = driver.findElement(By.id("searchInput"));

        searchInput.clear();
        searchInput.sendKeys(" ");
        searchInput.sendKeys(Keys.BACK_SPACE);

        System.out.println(
                "Search value: " + searchInput.getAttribute("value")
        );

        // 13. Ожидаем появления новой задачи
        By newTaskLocator = By.xpath(
                "(//*[contains(@class, 'task-name') and " +
                        "normalize-space(.)='Selenium automation task'])[last()]"
        );

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                newTaskLocator
        ));

        WebElement newTask = driver.findElement(newTaskLocator);

        System.out.println(newTask.getText());

        assertEquals("Selenium automation task", newTask.getText());

        // 14. Находим checkbox новой задачи
        By taskCheckLocator = By.xpath(
                "(//*[contains(@class, 'task-name') and " +
                        "normalize-space(.)='Selenium automation task'])[last()]" +
                        "/ancestor::*[.//button[contains(@class, 'task-check')]][1]" +
                        "//button[contains(@class, 'task-check')]"
        );

        wait.until(ExpectedConditions.elementToBeClickable(
                taskCheckLocator
        ));

        WebElement taskCheck = driver.findElement(taskCheckLocator);

        // 15. Проверяем начальное состояние
        assertTrue(taskCheck.isDisplayed());

        assertFalse(
                taskCheck.getAttribute("class").contains("done"),
                "Новая задача уже отмечена выполненной"
        );

        // 16. Отмечаем задачу выполненной
        taskCheck.click();

        // 17. Ожидаем изменения класса после перерисовки DOM
        wait.until(ExpectedConditions.attributeContains(
                taskCheckLocator,
                "class",
                "done"
        ));

        // 18. Проверяем конечное состояние
        WebElement updatedTaskCheck = driver.findElement(taskCheckLocator);

        assertTrue(
                updatedTaskCheck.getAttribute("class").contains("done"),
                "Статус задачи не изменился на выполненный"
        );

        //19.Найти кнопку удаления
        WebElement newTask5 = driver.findElement(newTaskLocator);

        WebElement taskContainer = newTask5.findElement(
                By.xpath("./ancestor::*[.//button[contains(@class, 'task-check')]][1]")
        );

        System.out.println("TASK HTML: " + taskContainer.getAttribute("outerHTML"));

        //20. Открываем меню задачи
        //Запоминаем id задачи
        String taskId = taskContainer.getAttribute("data-task");
        // Находим кнопку меню
        WebElement taskMenu = taskContainer.findElement(
                By.cssSelector("button.task-menu")
        );

        // Нажимаем на неё
        taskMenu.click();

        // Находим контейнер действий
        WebElement taskActions = taskContainer.findElement(
                By.cssSelector(".task-actions")
        );

        // Проверяем состояние меню
        System.out.println("Menu displayed: " + taskActions.isDisplayed());
        System.out.println("Menu HTML: " + taskActions.getAttribute("outerHTML"));

        // Находим кнопку удаления
        WebElement deleteButton = taskActions.findElement(
                By.cssSelector("button[data-delete]")
        );

        JavascriptExecutor js2 = (JavascriptExecutor) driver;

        System.out.println("Delete HTML: " + deleteButton.getAttribute("outerHTML"));
        System.out.println("Delete displayed: " + deleteButton.isDisplayed());
        System.out.println("Delete enabled: " + deleteButton.isEnabled());

        System.out.println(
                "Delete CSS display: " +
                        js2.executeScript("return getComputedStyle(arguments[0]).display", deleteButton)
        );

        System.out.println(
                "Delete CSS visibility: " +
                        js2.executeScript("return getComputedStyle(arguments[0]).visibility", deleteButton)
        );
        System.out.println(
                "Delete opacity: " +
                        js.executeScript(
                                "return getComputedStyle(arguments[0]).opacity",
                                deleteButton
                        )
        );

        System.out.println(
                "Delete dimensions: " +
                        js.executeScript(
                                "return arguments[0].getBoundingClientRect().toJSON()",
                                deleteButton
                        )
        );

        System.out.println(
                "Delete offsetWidth: " +
                        js.executeScript(
                                "return arguments[0].offsetWidth",
                                deleteButton
                        )
        );

        System.out.println(
                "Delete offsetHeight: " +
                        js.executeScript(
                                "return arguments[0].offsetHeight",
                                deleteButton
                        )
        );
        // Прокручиваем страницу к кнопке удаления
        js.executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                deleteButton
        );

        // Проверяем видимость после прокрутки
        System.out.println(
                "Displayed after scroll: " + deleteButton.isDisplayed()
        );
        assertTrue(deleteButton.isDisplayed());

        // Ожидаем, пока кнопка станет доступной для клика
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton));

        // Нажимаем удалить
        deleteButton.click();

        //Отрабатываем алерт
        wait.until(ExpectedConditions.alertIsPresent());

        Alert alert = driver.switchTo().alert();

        assertEquals("Удалить эту задачу?", alert.getText());

        alert.accept();

        //Проверка отображения после удаления
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".task-row[data-task='" + taskId + "']")
        ));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}