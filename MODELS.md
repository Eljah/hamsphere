# Модели HamSphere

## Хомяк в зеркале

В зеркалах коридоров использована модель [Pet Hamster от Mint](https://mint.gg/free-3d-models/pet-hamster), опубликованная под [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/). [Исходный GLB](https://mint.gg/free-3d-models/download/pet-hamster.glb) имеет SHA-256 `0967a4f4280792d565e5ebf2843aed3d0e2fffe6c7e83fdfa6ab0139d9071286`.

Сохранены 19 512 треугольников, UV-развёртка и оригинальная текстура окраски 2048 × 2048. Хвост укорочен, чтобы поместиться в шар. Для повторного импорта скачайте GLB и выполните из корня проекта на JDK 17 команду `java extras/ImportHamster.java pet-hamster.glb`. Она сверяет контрольную сумму, упаковывает координаты, нормали, UV и индексы в `assets/hamster.bin` и извлекает `assets/hamster.jpg`. Игра загружает оба файла из своей сборки.

За движение головы, передних лап, дыхание и шаги отвечают `Hamster.java` и `hamster.vert`. Рама, зеркальная поверхность и прозрачная оболочка шара сделаны для HamSphere. Для каждого глаза `HallMirror.java` отражает камеру относительно плоскости стекла. Отражённая сцена и обычная сцена используют одно состояние игры.

## Интерьеры

В комнатах использованы модели из [Furniture Kit 2.0](https://kenney.nl/assets/furniture-kit) автора Kenney. Они распространяются по [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/). Это разрешает переработку, встраивание и распространение, в том числе коммерческое.

Файлы GLB получены из [зеркала openPlan3D](https://github.com/laanlabs/openPlan3D/tree/main/static/models). Для каждого файла проверено совпадение SHA-256 с [перечнем оригинальных моделей](https://github.com/laanlabs/openPlan3D/blob/main/docs/furniture-provenance.json). [Исходное уведомление Kenney](https://github.com/laanlabs/openPlan3D/blob/main/static/models/furniture-kit-License.txt).

Перед встраиванием в `FurnitureKit.java` применены преобразования узлов GLB, объединены вершины с одинаковыми координатами и сохранены номера материалов для переназначения цвета, дерева, ткани и металла. XYZ масштабированы по границам модели и округлены до 12 бит. Формат описан в коде декодера. Во время игры внешние файлы не загружаются.

| Исходная модель | SHA-256 до преобразования |
| --- | --- |
| [bear.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/bear.glb) | `fd87c08f81dcd652b1f7f61afae9d1f040fa1322ac4ddda6f543ed423b954aed` |
| [bedBunk.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/bedBunk.glb) | `a3eccbc4a04340dd84878d959e15eede76f517fb8d4de6862ca46877c88d764e` |
| [ceilingFan.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/ceilingFan.glb) | `5fdf7b3c4328875462c9887c6b1f2fad08126ea42e758cf86534639b9ea72044` |
| [chairDesk.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/chairDesk.glb) | `46406619186034cbe92b19b79a5f1a8e3f442a17a70a7524ef2c0ad0f35095c6` |
| [coatRackStanding.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/coatRackStanding.glb) | `d8231c22dab63ceb9fc8678f6c8ceafc62afa8726b51a73b4ce349043d3cdc91` |
| [kitchenCoffeeMachine.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/kitchenCoffeeMachine.glb) | `063f582c6fa0f00a9f24e3393dac2295491c4becdaf5513c893ab1a2826b6ec3` |
| [kitchenSink.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/kitchenSink.glb) | `7b9610277d71f00dcf1bba49cf4d98d77ce5177e84bf76c7da2f8893e542f743` |
| [loungeChairRelax.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/loungeChairRelax.glb) | `def698179e44de6cd17f4cfc2730273da54dd25458a29b079fbf4468abe5d98e` |
| [plantSmall3.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/plantSmall3.glb) | `1aa38b1b22bd19fa4f9f3abd8c4cbf50da2d6fa721cf1f9aa4d80bb89b1bef94` |
| [radio.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/radio.glb) | `1ba93d6ba6f049750853b4652b92f286f2898e527695a0705b75cc7615897fed` |
| [speaker.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/speaker.glb) | `78230b9fb382a937cb19e4bf7556ee9402d33ac80b1baaee2d2eb89493cfa1fc` |
| [televisionVintage.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/televisionVintage.glb) | `eb144cc8fb1e7f761e3665226e4266c8868679421d21d6548f24d2abad7c67cf` |
| [washerDryerStacked.glb](https://github.com/laanlabs/openPlan3D/blob/main/static/models/washerDryerStacked.glb) | `efcc2155ef170092dc2602a98179380de3442c2500998a6ca37cc5554d275676` |

Окна, двери, молдинги, орнаменты ковров, текстиль, диван, камин, часы, картины, светильники, комнатные растения, книги, мелочи быта и остальные элементы вне этого списка построены для игры из геометрии в коде. Цвета и размеры подбираются в `Interiors.java`.
