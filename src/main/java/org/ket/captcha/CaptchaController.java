package org.ket.captcha;


import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Контроллер управляющий интерфейсом капчи
public class CaptchaController {

    // Контейнер-сетка в который помещаются изображения с частями капчи
    @FXML
    private GridPane captchaPane;

    private Image captchaImage;
    private double oneImageWidth;
    private double oneImageHeight;
    private List<ImageCoordinates> imageCoordinatesList;
    private List<Integer> orderList;

    // Вложенный класс хранящий в себе координаты части картинки
    private static class ImageCoordinates {
        private final double x;
        private final double y;

        public ImageCoordinates( double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    // Метод инициализации
    @FXML
    private void initialize() {
        captchaImage = new Image(CaptchaApplication.class.getResourceAsStream("captcha-image-2.jpg"));
        calculateToDimension();
        randomiseImages();
        setRandomiseImages();
    }

    // Метод обнаружения перетаскивания
    @FXML
    private void handleDragDetection(MouseEvent mouseEvent) {
        /*
         * Получение источника перемещения (из какого элемента перетаскивается)
         * Создание события DragNDrop
         */
        ImageView imageView = (ImageView) mouseEvent.getSource();
        int imageViewPosition = captchaPane.getChildren().indexOf(imageView);
        Dragboard db = imageView.startDragAndDrop(TransferMode.MOVE);

        // Создание данных в буфере обмена с индексом изображения и внесение его в событие перемещения
        ClipboardContent cb = new ClipboardContent();
        cb.putString(String.valueOf(imageViewPosition));
        db.setContent(cb);

        // Остановка дальнейшей обработки события
        mouseEvent.consume();
    }

    // Присваивание всем частям капчи готовности принять Move передвижения
    @FXML
    private void handleDragOver(DragEvent dragEvent) {
        dragEvent.acceptTransferModes(TransferMode.MOVE);
    }

    // Метод принятия DragNDrop действия и его дальнейшая обработка
    @FXML
    private void handleDrag(DragEvent dragEvent) {
        /*
         * Получение индекса положения картинки из события
         * Вычисление по нему части изображения которая в нём отображена
         * Присваивание этой части изображения своей
         */
        int imageViewPosition = Integer.parseInt(dragEvent.getDragboard().getString());
        int index = orderList.get(imageViewPosition);
        ((ImageView) dragEvent.getSource())
                .setViewport(new Rectangle2D(imageCoordinatesList.get(index).x, imageCoordinatesList.get(index).y, oneImageWidth, oneImageHeight));

        /*
         * Получение индекса положения отображения-приёмщика
         * Вычисления по нему части изображения, которая отображается в данном отображении
         * Присваивании отображению-отправителю части картинки отображения-приёмщика
         */
        int reverseViewPosition = captchaPane.getChildren().indexOf((ImageView) dragEvent.getSource());
        int reverseIndex = orderList.get(reverseViewPosition);
        ((ImageView) captchaPane.getChildren().get(imageViewPosition))
                .setViewport(new Rectangle2D(imageCoordinatesList.get(reverseIndex).x, imageCoordinatesList.get(reverseIndex).y, oneImageWidth, oneImageHeight));

        // Замена местами индекса отображения - часть изображения для отображения у отправителя и приёмщика
        orderList.set(imageViewPosition, reverseIndex);
        orderList.set(reverseViewPosition, index);

        /*
         * Проверка выложены ли части изображения правильно
         * В случае успеха - закрытие приложения
         * В дальнейшем может изменено на закрытие окна и выдачи успеха прохождения капчи
         */
        if (captchaVerification()) {
            System.exit(0);
        }
    }

    // Метод вычисления размеров частей изображения
    private void calculateToDimension() {
        // Получение ширины изображения и вычисления размера одного элемента
        double imageWidth = captchaImage.getWidth();
        oneImageWidth = captchaImage.getWidth() / 3;
        oneImageHeight = captchaImage.getHeight() / 3;
        imageCoordinatesList = new ArrayList<>(List.of(new ImageCoordinates(0, 0)));

        // Логика вычисления и занесения размеров в массив
        for (int i = 0;i != 9; i++) {

            if ((imageCoordinatesList.get(i).x + oneImageWidth) == imageWidth) {
                imageCoordinatesList.add(new ImageCoordinates(0, imageCoordinatesList.get(i).y + oneImageHeight));
                continue;
            }

            imageCoordinatesList.add(new ImageCoordinates(imageCoordinatesList.get(i).x + oneImageWidth, imageCoordinatesList.get(i).y));
        }
    }

    // Метод перемешивания частей изображений
    private void randomiseImages() {
        orderList = new ArrayList<>(9);

        for (int i = 0; i != 9; i++) {
            orderList.add(i);
        }

        Collections.shuffle(orderList);
    }

    // Вставка перемешанных изображений
    private void setRandomiseImages() {
        int count = 0;
        for (Integer i : orderList) {
            ImageView imageView = (ImageView) captchaPane.getChildren().get(count);

            imageView.setImage(captchaImage);
            imageView.setViewport(new Rectangle2D(imageCoordinatesList.get(i).x, imageCoordinatesList.get(i).y, oneImageWidth, oneImageHeight));

            count++;
        }
    }

    // Метод проверки совпадение частей отображения с изначальными позициями
    private boolean captchaVerification() {
        for (int i : orderList) {
            if (i != orderList.indexOf(i)) {
                return false;
            }
        }
        return true;
    }
}