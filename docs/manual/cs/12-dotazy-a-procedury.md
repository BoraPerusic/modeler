# Dotazy a procedury

Kromě tabulek a entit umí TTR zaznamenat **dotazy** a **uložené procedury**, které k modelu patří. Umožní vám zachytit znovupoužitelné SQL, parametrizované výběry a signatury procedur jako prvotřídní, dokumentované objekty, ne jako volné řetězce roztroušené po aplikaci.

Obojí žije ve schématu `query`:

```ttr
schema query
```

## Dotazy

`query` pojmenovává část dotazovací logiky, v uvedeném jazyce, s volitelnými parametry:

```ttr
def query nejprodavanejsi_artikly {
    description: "Nejprodávanější artikly podle celkové tržby z řádků.",
    language: SQL,
    parameters: [
        { name: datum_od, type: date, label: "Datum od" },
        { name: datum_do, type: date, label: "Datum do" }
    ],
    sourceText: """
        SELECT z.NAZEV_ZBOZI, SUM(p.MNOZSTVI * p.CENA) AS trzba
        FROM PRODEJE p
        JOIN QZBOZI_DF z ON z.IDZBOZI = p.IDZBOZI
        WHERE p.DATUM BETWEEN :datum_od AND :datum_do
        GROUP BY z.NAZEV_ZBOZI
        ORDER BY trzba DESC
    """
}
```

- **`language`** — jeden z `SQL`, `TRANSFORMATION_DSL`, `DATAFRAME_DSL` nebo `REL_NODE`. Říká konzumentům, jak interpretovat `sourceText`.
- **`parameters`** — seznam objektů `{ name, type, label }`. `name` je holý identifikátor, `type` používá standardní typový systém a `label` je zobrazovaný řetězec.
- **`sourceText`** — tělo dotazu, obvykle řetězec v trojitých uvozovkách. TTR ho ukládá doslovně; SQL neparsuje ani neověřuje.

Hodnota deklarace dotazu v TTR je v dokumentaci a dohledatelnosti: objeví se v přehledu symbolů, nese popis, explicitně uvádí své parametry a sedí ve verzování vedle modelu, který dotazuje.

## Procedury

`procedure` zachycuje **signaturu** uložené procedury — její parametry (se směrem) a její výstupní sloupce:

```ttr
def procedure uzavri_dobropis {
    description: "Označí dobropis jako uzavřený a vrátí počet dotčených řádků.",
    parameters: [
        { name: id_dobropisu, type: int, label: "ID dobropisu", direction: IN },
        { name: pocet, type: int, label: "Počet uzavřených", direction: OUT }
    ],
    resultColumns: [
        def column ID_DOBROPISU { type: int },
        def column STAV         { type: int }
    ]
}
```

- **`parameters`** — jako u dotazu, plus `direction` s hodnotou `IN`, `OUT` nebo `INOUT`.
- **`resultColumns`** — tvar toho, co procedura vrací, zapsaný jako inline definice `def column` (stejný druh jako sloupce tabulky).

Stejně jako u pohledů a dotazů zaznamenává TTR *kontrakt*, ne tělo implementace. To stačí k tomu, aby model dokumentoval, co procedura očekává a vrací, a aby to nástroje uměly zobrazit.

## Kdy je použít

Po `query` a `procedure` sáhněte, když je část SQL součástí slovníku modelu — kanonická metrika, standardní výběr, procedura, kterou volají jiné systémy — a chcete ji mít popsanou, pojmenovanou a verzovanou na jednom místě. Pro jednorázové, aplikačně soukromé SQL není potřeba je modelovat. Jako zbytek TTR jsou i tyto definice popisy určené ke čtení a kontrole, nikoli ke spuštění samotným TTR.

Následující stránka opouští jazyk a věnuje se editoru — [práci ve VS Code](13-vscode.md) — kde se tohle všechno stává interaktivním.
