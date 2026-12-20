# SOLID

## Single responsibility

Данный принцип применим везде и всюду. Сложно его отрицать. А вот толкование уже
может различаться.

Возьмем например класс `com.github.starlessone.diceroller.service.DiceRollBroadcaster`.
У него одна ответственность и одна причина для внесения изменений - необходимость изменений в процессе
подписки/публикации бросков кубика. Соблюдение этого принципа позволяет реализовать класс и в дальнейшем не
возвращаться к его редактированию.

Представим, что мы не следуем данному принципу. И мы объединим классы
`com.github.starlessone.diceroller.service.DiceRollBroadcaster` и
`com.github.starlessone.diceroller.service.UsernameService`

    public class UsernameAndDiceRollBroadcasterService {

      private static final String USERNAME_KEY = "dice-roller-username";
      private static final Executor executor = Executors.newSingleThreadExecutor();
      private final Map<String, Set<Consumer<DiceRoll>>> roomSubscribers = new ConcurrentHashMap<>();
    ...

Во-первых, удлиннилось имя. К Java и так придираются из-за многословности, тут ещё и наименование класса
некрасивое получается. Во-вторых непонятно, что к чему тут относится. Нужен ли `executor` для работы с именем
пользователя?

Причин теперь изменять класс две, это и изменения в процессе работы подписки/публикации, а также
если меняется логика работы с именем пользователя.
Теоретически, если бы эти процессы пересекались, тут бы подошла композиция: создать третий сервис, который
будет использовать эти два сервиса для описания логики работы их смежного процесса.

## Open/closed principle

Код проекта открыт к расширению. Если функциональность будет дополняться -
можно расширять.

Представим, что у нас появились какие-то новые типы комнат, например закрытые паролем.

    public class PasswordProtectedRoom extends Room {
      private String passwordHash;
    ...

Используя принцип открытости к расширению мы смогли создать новый тип комнаты, который будет защищён
паролем.

Теперь представим, что изначальная реализация класса `com.github.starlessone.diceroller.entity.Room`
выглядела бы следующим образом:

    public final class Room {
      private UUID id;
    ...

В таком случае класс нарушает принцип открытости к расширению. Мы не сможем создать новый тип комнаты,
основываясь на уже существующем. И из-за этого в дальнейшем не получится соблюсти принцип подстановка Лисков.

## Liskov substitution principle

Для принципа подстановки тоже не хватает простору. Теоретически, если появятся
новые типы комнат, то адаптация сервиса RoomService для работы с любым наследником
будет реализовывать данный принцип.

Представим, что у нас несколько видов комнат: `Room`, `PasswordProtectedRoom`,
`DarkRoom` (имена пользователей скрыты). Допустим, появилась задача собрать список всех пользователей,
которые бросали кубики в комнатах. На входе у нас есть список с сущностями этих комнат.

Для соблюдения принципа подстановки Лисков, комнаты должны быть отнаследованы от базовой комнаты.

    ...
    public List<String> getUsers(List<? extends Room> rooms) {
      List<UUID> list = rooms.stream().map(Room::getId).toList();
      diceRollRepository.findAllByRoomUuids(list).stream().map(DiceRoll::getUsername).toList()
    }
    ...

Таким образом мы сможем работать с любым наследником как с базовой комнатой.

А теперь представим ситуацию, когда у нас не соблюдается данный принцип и все комнаты являются самостоятельными
классами:

    ...
    public List<String> getUsers(List<Room> rooms) {
      List<UUID> list = rooms.stream().map(Room::getId).toList();
      diceRollRepository.findAllByRoomUuids(list).stream().map(DiceRoll::getUsername).toList()
    }

    public List<String> getUsers(List<DarkRoom> rooms) {
      List<UUID> list = rooms.stream().map(DarkRoom::getId).toList();
      diceRollRepository.findAllByRoomUuids(list).stream().map(DiceRoll::getUsername).toList()
    }

    public List<String> getUsers(List<PasswordProtectedRoom> rooms) {
      List<UUID> list = rooms.stream().map(PasswordProtectedRoom::getId).toList();
      diceRollRepository.findAllByRoomUuids(list).stream().map(DiceRoll::getUsername).toList()
    }
    ...

В таком случае нам потребуется три метода для работы с каждой из комнат, а также, вероятно, потребуется
метод, чтобы эти результаты соединить в один.

## Interface segregation

В моем проекте не хватает различных моделей поведения для выделения каких-то
конкретных интерфейсов. У каждого интерфейса будет только одна реализация, если их
выделять.

Попробуем представить как бы мог выглядеть `DiceRollBroadcaster`, если бы он соблюдал принцип разделения
интерфейсов:

    public interface IDiceRollBroadcaster {
      void broadcast(DiceRoll roll);
    }

    public interface IDiceRollBroadcasterRegistrator {
      Registration register(String roomId, Consumer<DiceRoll> consumer);
    }

    class DiceRollBroadcaster implements IDiceRollBroadcaster, IDiceRollBroadcasterRegistrator {
    ...
      @Override
      public Registration register(String roomId, Consumer<DiceRoll> consumer) {
        ...
      }
    ...
      @Override
      public void broadcast(DiceRoll roll) {
      ...
      }
    ...

В таком случае получается, что и сервис можно было бы разбить на два класса, но
`IDiceRollBroadcaster` использовал бы `IDiceRollBroadcasterRegistrator` для публикации бросков его подписчикам.

## Dependency inversion

Данный принцип активно используется, реализуется с помощью dependency injection
фреймворка Spring

Рассмотри класс представления страницы комнаты, а конкретнее его конструктор:

    ...
      public RoomView(
          @Autowired UsernameService usernameService,
          @Autowired DiceRollService diceRollService,
          @Autowired DiceRollBroadcaster diceRollBroadcaster) {
    ...

С помощью аннотации `@Autowired` Spring при инициализации контекста предоставит экземпляры
запрошенных этим конструктором классов. Странице комнаты не нужно самостоятельно создавать
экземпляры нужных ей сервисов, таким образом мы соблюдаем принцип инверсии зависимостей.

Если бы в каждом классе мы создавали зависимости самостоятельно, то принцип бы, что очевидно,
не соблюдался бы. Представим ситуацию, когда так оно и есть.
Возьмем три страницы текущего проекта, в реализации каждой страницы есть зависимости.
Какие возникают проблемы при явном определении зависимостей в них через, например, создание экземпляров
сразу в каждом классе:

1) Возникают дубли сервисов, когда достаточно одиночки для каждого
2) При изменении конструкторов этих сервисов-зависимостей также потребуется вносить изменения
   в классах, которые создают его экземпляры. Таким образом мы ещё и SRP принцип нарушим, так как появится
   дополнительная причина для внесения изменений.

# YAGNI

I ain't gonna need interface segregation сейчас, можно сказать. В теории, если бы
каждый кубик кидался по своим каким-то правилам, то можно было бы выделить интерфейс
для "кубико-бросателя", который бы реализовывался для кждого кубика, но YAGNI.

Но также я его нарушил, когда добавлял профиль для запуска с подключением к БД
PostgreSQL. По-умолчанию приложение запускается с demo профилем и использует H2DB

# DRY

Дважды потребовалось проверять корректность строки для трансформации её в UUID -
выделился утилитный класс `com.github.starlessone.diceroller.util.UUIDUtils`, в котором находится данная проверка.
Класс `com.github.starlessone.diceroller.service.UsernameService` появился по такой же причине, когда
потребовалась возможность менять имя пользователя как на главное странице, так и сразу в комнате.
