# Del 1: Kotlin och Spring Boot
## 1. MainController och Spring MVC
### a. Förklara syftet med MainController i applikationen. Beskriv hur controllern samverkar med: 
- Modellen (Model).
- Vyn (Thymeleaf).
- TheaterService och BookingService.

En klass annoterad med @Controller ansvarar över att ta emot och tolka HTTP-förfrågningar från webbläsaren och 
samverkar med service-klasser för att bearbeta affärslogik. MainController i projektet får sina beroenden injicerade
via konstruktorn (TheaterService, BookingService och SeatRepository). Controllerns uppgift är då: ta emot förfrågan - 
lägga resultatet i modellen - bestämma vilken vy som ska renderas.

Modellen är ett interface som används för att överföra data eller attribut från controller-lagret till våra vyer.
Spring injicerar automatiskt en implementation av interfacet när man deklarerar `Model model` som parameter.
Controller-klassen lägger in data med: `model.addAttribute("bean", CheckAvailabilityBackingBean())` och vyn kommer åt
det med namnet "bean".

Thymeleaf är motorn som ser till att vi ser ett resultat på webbsidan. Controller-klassen returnerar en sträng och
då letar Spring upp motsvarande HTML-fil i resources/templates. Därefter ersätter Thymeleaf th-attributet med den 
faktiska datan från modellen.

TheaterService står för affärslogiken för teaterns platser och levererar platserna med find()-metoden. 
Controller-klassen anropar och skickar vidare resultatet till modellen. Egenskapen theaterService.seats används i 
createInitialData() för att hämta alla platser när databasen seedas.

BookingService står för bokningslogiken och avgör om en plats är tillgänglig för bokning och controller-klassen anropar 
med isSeatFree()-metoden och skickar vidare ett svar i vyn.

SeatRepository används i createInitialData() för att spara alla platser i databasen via saveAll().

### b. Förklara vad som händer när användaren skickar formuläret för att kontrollera en plats.

När användaren skickar formuläret skickas det en HTTP-POST-förfrågan till /checkAvailability och Spring matchar den 
mot `@PostMapping("/checkAvailability")` i controller-klassen. Metoden tar emot en CheckAvailabilityBackingBean via
`@ModelAttribute("bean")` och håller koll på fälten i klassen. Sedan letar metoden `theaterService.find()` upp den valda 
platsen och returnerar den. Om ingen plats hittas sätts `bean.result` till "Seat not found". Om platsen hittas anropas
`bookingService.isSeatFree(selectedSeat)`, som returnerar true/false:

```kotlin
bean.result = if (selectedSeat == null) {
    "Seat not found"
} else {
    val available = bookingService.isSeatFree(selectedSeat)
    "Seat $selectedSeat is ${
        if (available) "available" else "booked"
    }"
}
```

## 2. Kotlin jämfört med Java
### a. Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation?  Beskriv minst tre fördelar och ge exempel på hur de kan användas i projektet.

En stor skillnad mellan kotlin och java är att kotlin har mer koncis kod, och kräver inte lika mycket kod. Et exempel 
som visar detta tydligt är om vi kollar på Seat-klassen i projektet:

```kotlin
@Entity
@Table(name = "seats")
class Seat (
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null) {
    override fun toString(): String = "Seat $seatRow-$num $$price ($description)"
}
```

```java
@Entity
@Table(name = "seats")
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private char seatRow;
    private int num;
    private BigDecimal price;
    private String description;

    protected Seat() {
    }

    public Seat(char seatRow, int num, BigDecimal price, String description) {
        this.seatRow = seatRow;
        this.num = num;
        this.price = price;
        this.description = description;
    }

    public Long getId() { return id; }
    public char getSeatRow() { return seatRow; }
    public int getNum() { return num; }
    public BigDecimal getPrice() { return price; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return "Seat " + seatRow + "-" + num + " $" + price + " (" + description + ")";
    }

}
```
Jämför vi dessa exempel ser vi att javas version är nästan tre gånger så stor! Detta beror bland annat på att kotlin
automatiskt har getters utan att vi behöver skriva det. En annan anledning är kotlins primärkonstruktor.

Något annat som är bra med kotlin är nullhanteringen. I kotlin antas alla värden vara icke-null om man inte anger de som
nullable med ?-operatorn. I till exempel Seat-klassen ser vi att seatRow, num, price och description aldrig kan vara
null, till skillnad från `var id: Long? = null`. Detta gör att man får eventuella fel redan vid kompilering istället
för NullPointerException vid körning.

En tredje fördel med kotlin är hur smidigt konstruktor injektion är. Här injicerar vi till exempel tre beroenden:

```kotlin
@Controller
class MainController (
    private val theaterService: TheaterService, 
    private val bookingService: BookingService, 
    private val seatRepository: SeatRepository)
```

I java hade det krävt separata fält och en konstruktor och resulterat i en controller som inte är lika ren.

## 3. Förbättra find()-funktionen
### a. Vilket problem kan uppstå med den ursprungliga implementationen om den efterfrågade platsen inte finns?
### b. Skriv om funktionen så att den kan hantera situationen där platsen inte finns.

Eftersom returtypen seat är icke-nullable så finns risken för undantag (NoSuchElementException) eller kompileringsfel.
Lösningen på problemet är att låta find() returnera `Seat?` vilken är nullable, och att metoden returnerar null ifall 
ingen plats matchar.

```kotlin
fun find(seatRow: Char, num: Int): Seat? {
    for(seat in hiddenSeats) {
        if (seat.seatRow == seatRow && seat.num == num) {
            return seat
        }
    }
    return null
}
```

### c. Funktionen ska nu kunna returnera null. Vilka andra delar av koden påverkas av att funktionens returtyp ändras?
### d. Visa hur den berörda koden i MainController behöver uppdateras så att applikationen kan hantera både situationen där platsen finns och situationen där den inte finns.

I controller-klassen anropar checkAvailability() find-metoden och därför behöver vi skriva nullhantering här:

```kotlin
bean.result = if (selectedSeat == null) {
    "Seat not found"
} else {
    val available = bookingService.isSeatFree(selectedSeat)
    "Seat $selectedSeat is ${
        if (available) "available" else "booked"
    }"
}
```

Det påverkar också `bean.result` som måste kunna visa "platsen finns inte". Allt som anropar find()-metoden
måste ha nullhantering.

# Del 2: Kotlin JPA övningar

## 1. Seat och SeatRepository
### a. Förklara rollen av Seat-entiteten och SeatRepository i applikationen. Hur interagerar de med Hibernate?
### b. Beskriv hur de samverkar med Hibernate och databasen.

Seat är en JPA-entitet och mappas mot en tabell i databasen. 

SeatRepository är ett Spring Data JPA-repository som ärver JpaRepository<Seat, Long>. Spring genererar en 
implementation vid uppstart med färdiga metoder som save, saveAll, findById och findAll. Dess roll är att vara lagret 
mellan applikationen och databasen. I projektet används det i createInitialData(), där seatRepository.saveAll(seats) 
sparar alla platser till databasen.

Det är hibernate som läser av entity-klasser och bygger mappningen mellan klasser och tabeller. När till exempel 
seatRepository.saveAll(seats) anropas är det hibernate som översätter till SQL ("INSERT INTO seats") och kör mot 
databasen.

## 2. Nullsäkerhet i Kotlin och JPA
### a. Hur fungerar nullsäkerhet i Kotlin? Förklara särskilt:
- Skillnaden mellan en nullable och en non-nullable variabel.
- Varför ett databasgenererat ID kan behöva vara nullable i en JPA-entitet.
- Hur man kan hantera ett värde som eventuellt är null.

Kotlin har inbyggd nullsäkerhet och säger att varje typ antingen är icke-null eller nullable vilket bestäms av 
?-operatorn. En typ utan operatorn kan aldrig tilldelas null utan kompileringsfel, och om typen använder operatorn måste
denna null-hanteras innan användning (till exempel med if (x != null)). Detta är stor skillnad från java där referenser 
kan vara null utan kompileringsproblem - istället får man ett otrevligt undantag som heter NullPointerException.

Anledningen till varför id:t i projektet behöver vara nullable är just för att databasen genererar det - alltså finns 
det inte vid start.

Ett potentiellt nullvärde kan hanteras med en enkel if-sats:

```kotlin
bean.result = if (selectedSeat == null) {
    "Seat not found"
} else {
    val available = bookingService.isSeatFree(selectedSeat)
    "Seat $selectedSeat is ${
            if (available) "available" else "booked"
    }"
}
```
Istället för att använda till exempel `if(thing!=null) thing.toUpperCase()` kan man använda safe call.operatorn ?, 
detta skulle istället se ut såhär: `thing?.toUpperCase()`.

Man kan även använda elvis-operatorn ?: som sätter ett standardvärde om ett värde är null, till exempel:
```kotlin
val thing: String? = null
val result = thing?.uppercase() ?: "no value"
println(result)
```

Till sist finns det nåt som hete non-null asserted opperator !! vilket vi kan använda när vi vill understryka för 
kotlin att ett värde inte är null - då behövs ingen null-hantering. Risken med operatorn är att ifall värdet verkligen 
är null vid körning kommer undantag kastas.

?. (safe call), ?: (Elvis) och !! (kastar undantag)


## 3. Skapa initial data
### Vad gör funktionen createInitialData() i MainController?
- Varifrån kommer informationen om platserna?
- Vad gör seatRepository.saveAll()?
- Hur sparas informationen i databasen?
- Vad händer när funktionen anropar homePage(model)?

Metoden createInitialData() hämtar listan av platser från TheaterService och sparar informationen med hjälp av 
SeatRepository-metoden `saveAll(seats)`. Sen skickas man till startsidan med hjälp av `return homePage(model)`. 
Metoden körs när användaren går till `/bootstrap`. Själva platserna kommer inte från databasen - de skapas i 
konstruktorn i TheaterService när applikationen startar. Den loopar igenom raderna A-O och platserna 1-36 och sätter 
pris samt beskrivning med funktionerna `getPrice()` och `getDescription`. 

Informationen sparas till databasen med hjälp av `saveAll(seats)`. Detta funkar tack vare Spring Data JPA - Seat är en 
entitet och SeatRepository ärver från JpaRepository. Detta gör att metoden kan ta listan och spara varje Seat som en 
rad (INSERT/UPDATE) i databastabellen.

När homePage(model) anropas skapas ett objekt av CheckAvailabilityBackingBean() som läggs till i modellen med namnet 
"bean". Sen returneras vyn "seatBooking" vilket innebär att användaren ser startsidan.

## 4. Hämta platser från databasen
### Skriv ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad, till exempel rad A.
### Förklara också hur Spring Data JPA vet vilken fråga som ska köras utifrån metodens namn.

I SeatRepository hade man kunnat ha `fun findBySeatRow(seatRow: Char): List<Seat>`.
Spring Data JPA läser metodnamnet vid körning och översätter till en SQL-fråga vilket blir `SELECT * FROM seats WHERE
seatRow = ?`.

## 5. Vanlig klass eller data class?
### Förklara varför en vanlig klass ofta är ett bättre val för JPA-entiteter.
### Nämn minst två egenskaper hos Kotlin data class som kan skapa problem när klassen används som en JPA-entitet.

Vanlig klass passar bättre i detta fallet eftersom en JPA-entitet är föränderlig och har ett id som sätts av hibernate 
när den sparas. En data klass genererar flera metoder automatiskt vilket gör det rörigt:
- Till exempel equals() och hashCode() som genereras automatiskt. Detta blir problematiskt då i vårt projekt - id är
null i början och får värdet senare. Då ändras hashCode() och objektet kan hamna fel i ett set eller en map och tappas 
bort av hibernate.
- copy()-metoden skapar en kopia av klassen - men hibernate håller koll på den originella entiteten. Detta kan också bli 
problematiskt och förändringar kan missas. Kopian är ju ett nytt objekt och kan bli en separat rad i databasen.

## 6. Databasgenererade ID:n 
### I Seat-entiteten används @Id och @GeneratedValue.
### Förklara:
- Vad dessa annoteringar gör.
- När ID:t får sitt värde.
- Varför ID-fältet kan deklareras som Long? och få startvärdet null.

@Id-annotationen används för att definiera en primärnyckel för en JPA-entitet vilket kan unikt identifiera varje instans
i databasen. @Id talar om för hibernate vilket fält som är primärnyckeln. Detta används med annotationen @GeneratedValue 
för att automatiskt generera id:n. @GeneratedValue specificerar också vilket sätt vi vill generera id:n på, till exempel 
AUTO eller IDENTITY. Tack vare detta behöver vi aldrig sätta id:n manuellt.

I projektet sätts id:t först när entiteten sparas - vid save() eller saveAll(), innan dess är det null. Eftersom id:t är 
null i början måste fältet vara nullable vilket vi gör med ?-operatorn.


