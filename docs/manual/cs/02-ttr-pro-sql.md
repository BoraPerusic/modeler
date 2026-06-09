# TTR pro uživatele SQL

## Jedna myšlenka

V SQL existuje jen jeden popis dat: fyzické schéma. Tabulky a sloupce *jsou* model. Když chcete mluvit o „artiklu“ jako o obchodním pojmu, ukážete na tabulku `QZBOZI_DF` a všichni přikývnou.

TTR tyto dvě věci záměrně odděluje. Je tu **fyzický** pohled — vaše skutečné tabulky s jejich skutečnými (často kryptickými) názvy — a **konceptuální** pohled — čisté obchodní entity jako `artikl` a `produkt`, pojmenované tak, jak o nich mluví byznys. TTR umožní zapsat oba a poté **deklarovat, jak se k sobě hlásí**.

Proč se s tím zatěžovat? Protože v každém reálném systému se ty dva pohledy rozcházejí. Tabulka se jmenuje `QZBOZI_DF`, ale byznys jí říká „artikl“. Jedna entita je poskládaná ze tří tabulek; jedna tabulka stojí za dvěma entitami. Sloupec se jmenuje `IDSKUPZBOZI`, ale znamená „produkt“. V SQL tento překlad nosíte v hlavě. V TTR ho zapíšete jednou a nástroje ho navždy hlídají.

## Stejný model dvěma způsoby

Takto vypadá artikl v SQL:

```sql
CREATE TABLE QZBOZI_DF (
    IDZBOZI       INT NOT NULL PRIMARY KEY,
    KOD_ZBOZI     VARCHAR(40),
    NAZEV_ZBOZI   VARCHAR(255),
    IDSKUPZBOZI   INT
);
```

Fyzický pohled (`db`) v TTR říká totéž:

```ttr
schema db namespace dbo

def table QZBOZI_DF {
    primaryKey: ["IDZBOZI"],
    columns: [
        def column IDZBOZI     { type: int, isKey: true },
        def column KOD_ZBOZI   { type: text, optional: true },
        def column NAZEV_ZBOZI { type: text, optional: true },
        def column IDSKUPZBOZI { type: int, optional: true }
    ]
}
```

Zatím je to jen SQL se složenými závorkami. Novinkou je konceptuální pohled (`er`), kde popisujete *obchodní* entitu — žádné názvy tabulek, žádné fyzické názvy sloupců, jen pojem:

```ttr
schema er namespace entity

def entity artikl {
    nameAttribute: název_artiklu,
    attributes: [
        def attribute id_artiklu    { type: int, isKey: true },
        def attribute kód_artiklu   { type: text, optional: true },
        def attribute název_artiklu { type: text, optional: true },
        def attribute id_produktu   { type: int, optional: true }
    ]
}
```

A pohled `map` deklaruje vzájemné přiřazení — tato entita žije v oné tabulce, tento atribut je oním sloupcem:

```ttr
schema map

def er2db_entity artikl { entity: er.entity.artikl, target: { table: db.dbo.QZBOZI_DF } }

def er2db_attribute artikl.id_artiklu  { attribute: er.entity.artikl.id_artiklu,  target: { column: db.dbo.QZBOZI_DF.IDZBOZI } }
def er2db_attribute artikl.kód_artiklu { attribute: er.entity.artikl.kód_artiklu, target: { column: db.dbo.QZBOZI_DF.KOD_ZBOZI } }
```

Pro ten třetí blok nemá SQL obdobu. Je to explicitní, ověřitelné tvrzení, že konceptuální `artikl.id_artiklu` je fyzicky uloženo v `QZBOZI_DF.IDZBOZI`. Když někdo sloupec přejmenuje, nástroje rozbité mapování označí.

## Slovníček

Konceptuální strana používá jiná slova než SQL. Skoro jedna ku jedné:

| Pojem v SQL | TTR (konceptuální / `er`) | Poznámka |
|---|---|---|
| Tabulka | **Entita** | Obchodní pojem. Obvykle stojí na jedné tabulce, ale ne vždy. |
| Sloupec | **Atribut** | Vlastnost entity. |
| Cizí klíč | **Relace** | Pojmenovaný vztah s explicitní kardinalitou (1-k-N atd.). |
| Řádek | (instance) | Nemodeluje se přímo; TTR popisuje strukturu, ne data. |
| Schéma (jmenný prostor) | **Jmenný prostor** | TTR jmenné prostory zachovává — viz níže. |
| — | **Role** | Sémantická značka jako `fact` nebo `dimension`. V SQL obdoba není. |

Pár pojmů je opravdu nových a vyplatí se je teď zafixovat:

- **Schéma** (v TTR) znamená *perspektivu* — `db`, `er`, `map`, `cnc` — nikoli databázový jmenný prostor. To je nejčastější zdroj nedorozumění u lidí od SQL.
- **Jmenný prostor** (namespace) je bližší obdobou SQL schématu: `dbo` v `db.dbo.QZBOZI_DF` hraje roli, jakou `dbo` hraje v `dbo.QZBOZI_DF`.
- **Balíček** (package) je modul — složka souvisejících souborů — blíž javovskému/pythonímu balíčku než čemukoli v SQL. Viz [Balíčky a importy](10-balicky-a-importy.md).
- **Role** klasifikuje entitu pro modelování datového skladu (`fact`, `dimension`, …). Viz [CNC role](09-cnc-role.md).

## Jak spolu pohledy souvisejí

Užitečné je držet si v hlavě toto:

```
  er (pojmy)             map (lepidlo)             db (fyzicky)
  ──────────             ─────────────             ────────────
  entity  artikl    ──►  er2db_entity      ──►     table   QZBOZI_DF
  attribute id_…    ──►  er2db_attribute   ──►     column  IDZBOZI
  relation artikl_produkt ─► er2db_relation ─►     fk      fk_artikl_produkt
```

Levý sloupec je to, jak uvažuje byznys. Pravý sloupec je to, jak je postavená databáze. Prostřední sloupec je překlad — zapsaný a hlídaný. Začít můžete z kterékoli strany — nejdřív namodelovat pojmy a namapovat je dolů na tabulky, nebo popsat existující tabulky a pojmy nad nimi vyzdvihnout — a TTR je s obojím spokojené.

Následující stránka ukazuje, jak se to celé porovnává se staršími YAML modely. Pokud jste je nikdy nepoužívali, můžete přeskočit rovnou na [Váš první model](04-prvni-model.md).
