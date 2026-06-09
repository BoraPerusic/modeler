# Schéma DB

Schéma `db` je fyzický pohled: skutečné tabulky, sloupce, klíče, indexy a cizí klíče. Je to ta část TTR nejblíže SQL DDL, takže tato stránka je hlavně o pojmenování jednotlivých částí.

Každý soubor (nebo sekce), který definuje fyzické objekty, začíná řádkem:

```ttr
schema db namespace dbo
```

`namespace` je název databázového schématu ve smyslu SQL — `dbo`, `public`, `sales`, podle toho, co používá vaše databáze. Stává se součástí cesty každého objektu: `db.dbo.QZBOZI_DF`.

## Tabulky a sloupce

```ttr
def table QZBOZI_DF {
    description: "Evidence všech artiklů a jejich vlastností.",
    primaryKey: ["IDZBOZI"],
    columns: [
        def column IDZBOZI     { type: int, isKey: true, description: "Unikátní identifikátor artiklu" },
        def column KOD_ZBOZI   { type: text, optional: true, indexed: true },
        def column NAZEV_ZBOZI { type: text, optional: true },
        def column IDSKUPZBOZI { type: int, optional: true, indexed: true }
    ]
}
```

`column` nese tyto vlastnosti:

- **`type`** — datový typ, jednoduchý (`int`) nebo strukturovaný (`{ type: decimal, length: 19, precision: 2 }`).
- **`optional`** — `true` udělá sloupec nullovatelným. **Sloupce jsou NOT NULL ve výchozím stavu**, opak konvence SQL, takže označujete to, co je nullovatelné, ne to, co není.
- **`isKey`** — značí sloupec jako součást klíče tabulky. Názvy klíčových sloupců uveďte i v `primaryKey` tabulky; `isKey` je příznak na úrovni sloupce.
- **`indexed`** — vyžádá si jednosloupcový index bez psaní samostatné definice `index`. Používejte pro běžný případ „tento sloupec by měl být indexovaný“.
- **`description`** — volný text, zobrazený při najetí myší.

## Indexy

Pro víceslupcové indexy, nebo když chcete index pojmenovat, použijte `def index` uvnitř seznamu `indices` tabulky:

```ttr
def table QZBOZI_DF {
    primaryKey: ["IDZBOZI"],
    columns: [ … ],
    indices: [
        def index IX_QZBOZI_KOD { columns: ["KOD_ZBOZI"] },
        def index IX_QZBOZI_SKUPINA_PODSKUPINA { columns: ["IDSKUPZBOZI", "IDXXPODSKUPZBOZI"] }
    ]
}
```

`columns` indexu je seznam názvů sloupců v pořadí. `type` indexu může být `primary`, `secondary`, `ordered`, `btree` nebo `fulltext`; pro běžný index ho vynechte.

## Omezení (constraints)

Omezení tabulky jdou do seznamu `constraints`:

```ttr
constraints: [
    def constraint UQ_QZBOZI_KOD { type: unique, columns: ["KOD_ZBOZI"] }
]
```

`type` je `unique` nebo `not_null` a `columns` vyjmenovává dotčené sloupce. (Jednosloupcové NOT NULL se obvykle vyjadřuje `optional: false` na sloupci, což je výchozí stav; omezení `not_null` použijte, když ho chcete pojmenovat explicitně.)

## Cizí klíče

Cizí klíč je **samostatná** definice, nikoli vnořená do tabulky, protože spojuje dvě tabulky:

```ttr
def fk fk_artikl_produkt {
    description: "Artikl odkazuje na nadřazený produkt.",
    from: [db.dbo.QZBOZI_DF.IDSKUPZBOZI],
    to: [db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI]
}
```

`from` a `to` jsou seznamy cest ke sloupcům, takže fungují i složené klíče — sloupce spárujte podle pozice:

```ttr
def fk fk_slozeny {
    from: [db.dbo.RADEK.ID_DOKLADU, db.dbo.RADEK.CISLO_RADKU],
    to:   [db.dbo.DOKLAD.ID_DOKLADU, db.dbo.DOKLAD.CISLO_RADKU]
}
```

Oba konce se kontrolují. Pokud `db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI` neexistuje, reference se označí.

Cizí klíč může překračovat hranice balíčků. V ukázkovém modelu podprodukt v `billing.invoicing` ukazuje na tabulku produktů — cíl pak používá plnou cestu:

```ttr
def fk fk_podprodukt_produkt {
    from: [db.dbo.QXXPODSKUPZBOZI.IDSKUPZBOZI],
    to:   [db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI]
}
```

Jak tyto delší cesty fungují, popisuje [Balíčky a importy](10-balicky-a-importy.md).

## Pohledy (views)

`view` je jako tabulka, ale podložená SQL místo úložiště. Dejte mu sloupce a `definitionSql`:

```ttr
def view aktivni_artikly {
    description: "Artikly s příznakem platnosti.",
    definitionSql: "SELECT * FROM QZBOZI_DF WHERE VLPLATI = 1",
    columns: [
        def column IDZBOZI     { type: int },
        def column NAZEV_ZBOZI { type: text, optional: true }
    ]
}
```

TTR řetězec SQL neparsuje ani neověřuje — ukládá ho doslovně. Sloupce, které deklarujete, jsou to, co vidí zbytek modelu (a diagramy).

## Úplný fyzický model

Dohromady vypadá fyzická strana katalogu produktů takto:

```ttr
schema db namespace dbo

def table QSKUPZBOZI_DF {
    primaryKey: ["IDSKUPZBOZI"],
    columns: [
        def column IDSKUPZBOZI   { type: int, isKey: true },
        def column KOD_SKUPZBOZI { type: text, optional: true, indexed: true },
        def column NAZEV_SKUPZBOZI { type: text, optional: true }
    ],
    constraints: [ def constraint UQ_QSKUPZBOZI_KOD { type: unique, columns: ["KOD_SKUPZBOZI"] } ]
}

def table QZBOZI_DF {
    primaryKey: ["IDZBOZI"],
    columns: [
        def column IDZBOZI     { type: int, isKey: true },
        def column KOD_ZBOZI   { type: text, optional: true, indexed: true },
        def column NAZEV_ZBOZI { type: text, optional: true },
        def column IDSKUPZBOZI { type: int, optional: true, indexed: true }
    ],
    constraints: [ def constraint UQ_QZBOZI_KOD { type: unique, columns: ["KOD_ZBOZI"] } ]
}

def fk fk_artikl_produkt {
    from: [db.dbo.QZBOZI_DF.IDSKUPZBOZI],
    to:   [db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI]
}
```

To je vše, co by SQL vyjádřilo přes `CREATE TABLE` a `ALTER TABLE … ADD CONSTRAINT`. Následující stránka tyto tabulky vyzdvihuje do obchodních pojmů pomocí [schématu ER](07-er-schema.md).
