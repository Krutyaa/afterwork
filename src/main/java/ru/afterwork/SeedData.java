package ru.afterwork;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class SeedData implements CommandLineRunner {
    private final AdventureRepository repository;

    SeedData(AdventureRepository repository) { this.repository = repository; }

    @Override public void run(String... args) { ensureStarterIdeas(); }

    void ensureStarterIdeas() {
        List<Adventure> starters = List.of(
                new Adventure("Найти самую тихую улицу", "Свернуть туда, где ещё не ходил. Взять кофе и никуда не спешить.", "Прогулка", 35),
                new Adventure("Ужин из незнакомого продукта", "Выбрать в магазине один ингредиент, который обычно проходишь мимо, и придумать с ним ужин.", "Вкус", 50),
                new Adventure("Закат с новой точки", "Подняться на мост, холм или крышу с видом. Телефон оставить в кармане на десять минут.", "Перезагрузка", 25),
                new Adventure("Книжный детектив", "Зайти в книжный и попросить продавца выбрать книгу, которую сам бы он подарил другу.", "Любопытство", 30),
                new Adventure("Фотоохота на цвет", "Выбрать цвет и найти вокруг пять вещей этого оттенка. Снять только одну.", "Творчество", 20),
                new Adventure("Маршрут по монетке", "На каждом перекрёстке подбрасывать монетку и идти туда, куда она покажет.", "Прогулка", 40),
                new Adventure("Завтрак на ужин", "Приготовить любимый завтрак вечером: сырники, омлет или большой тост. Накрыть стол как в выходной.", "Вкус", 35),
                new Adventure("Почтовая открытка в будущее", "Выбрать открытку и написать себе пару строк о том, что хочется помнить через год.", "Творчество", 25),
                new Adventure("Незнакомая остановка", "Доехать до незнакомой остановки на привычном маршруте и прогуляться по району полчаса.", "Любопытство", 45),
                new Adventure("Плейлист из случайных находок", "Попросить друзей прислать по одной песне и собрать общий саундтрек вечера.", "Люди", 30),
                new Adventure("Чайная дегустация дома", "Купить или достать три разных чая, заварить маленькими порциями и выбрать фаворита.", "Вкус", 30),
                new Adventure("Охота за красивыми дверями", "Найти в районе три двери с характером и придумать, кто за ними живёт.", "Прогулка", 40),
                new Adventure("Вечер без рекомендаций", "Выбрать фильм или альбом не по рейтингу, а закрыв глаза и ткнув пальцем в список.", "Перезагрузка", 100),
                new Adventure("Мини-пикник на подоконнике", "Собрать простой перекус, зажечь лампу потеплее и устроить пикник с видом из окна.", "Перезагрузка", 20)
        );
        Set<String> existingTitles = repository.findAll().stream()
                .map(Adventure::getTitle)
                .collect(Collectors.toSet());
        List<Adventure> missing = starters.stream()
                .filter(idea -> !existingTitles.contains(idea.getTitle()))
                .toList();
        if (!missing.isEmpty()) repository.saveAll(missing);
    }
}
