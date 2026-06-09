# YAML vs TTR

Pokud váš tým popisoval modely v YAML ještě před TTR, tato stránka mapuje staré tvary na nové. Pokud jste YAML modely nikdy nepoužívali, přeskočte na [Váš první model](04-prvni-model.md).

## YAML, který znáte

Starší souborový model vyjmenovával entity a uvnitř každé entity sloupce, které nesly *zároveň* obchodní název *i* fyzický databázový sloupec. Vztahy byly uvedené zvlášť, každý s doslovným SQL řetězcem `join`:

```yaml
entities:
  artikl:
    table: "QZBOZI_DF"
    entity_type: master
    name_column: "název_artiklu"
    code_column: "kód_artiklu"
    description: "Evidence všech artiklů a jejich vlastností."
    columns:
      - name: "id_artiklu"
        column: "IDZBOZI"
        type: "int"
        primary_key: true
        description: "Unikátní identifikátor artiklu"
      - name: "kód_artiklu"
        column: "KOD_ZBOZI"
        type: "varchar(40)"
        searchable: true
      - name: "název_artiklu"
        column: "NAZEV_ZBOZI"
        type: "varchar(255)"
      - name: "id_produktu"
        column: "IDSKUPZBOZI"
        type: "int"

  produkt:
    table: "QSKUPZBOZI_DF"
    entity_type: master
    columns:
      - name: "id_produktu"
        column: "IDSKUPZBOZI"
        type: "int"
        primary_key: true

relationships:
  artikl_produkt:
    from: "artikl"
    to: "produkt"
    type: "many-to-one"
    join: "QZBOZI_DF.IDSKUPZBOZI = QSKUPZBOZI_DF.IDSKUPZBOZI"
    description: "Artikl patří pod nadřazený produkt."
```

Všimněte si tří věcí, protože přesně ty se v TTR mění:

1. **Obchodní název a fyzický sloupec jsou na jednom řádku** (`name` + `column`). Mapování je implicitní a inline.
2. **Tabulka je na entitě** (`table: "QZBOZI_DF"`).
3. **Vztah je SQL řetězec** (`join: "..."`), který nikdo nekontroluje.

## Stejný model v TTR

TTR tyto tři věci vytahuje do pojmenovaných, kontrolovatelných částí. Obchodní strana se stává entitou `er`, fyzická strana tabulkou `db` a vzájemné přiřazení explicitními definicemi `map`.

```ttr
// er — obchodní pohled
schema er namespace entity

def entity artikl {
    description: "Evidence všech artiklů a jejich vlastností.",
    nameAttribute: název_artiklu,
    codeAttribute: kód_artiklu,
    roles: [master],
    attributes: [
        def attribute id_artiklu    { type: int, isKey: true },
        def attribute kód_artiklu   { type: text, optional: true },
        def attribute název_artiklu { type: text, optional: true },
        def attribute id_produktu   { type: int, optional: true }
    ]
}
```

```ttr
// db — fyzický pohled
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

```ttr
// map — vzájemné přiřazení, nyní explicitní a kontrolované
schema map

def er2db_entity artikl { entity: er.entity.artikl, target: { table: db.dbo.QZBOZI_DF } }
def er2db_attribute artikl.id_artiklu    { attribute: er.entity.artikl.id_artiklu,    target: { column: db.dbo.QZBOZI_DF.IDZBOZI } }
def er2db_attribute artikl.kód_artiklu   { attribute: er.entity.artikl.kód_artiklu,   target: { column: db.dbo.QZBOZI_DF.KOD_ZBOZI } }
def er2db_attribute artikl.název_artiklu { attribute: er.entity.artikl.název_artiklu, target: { column: db.dbo.QZBOZI_DF.NAZEV_ZBOZI } }
```

A vztah přestává být neprůhledným SQL řetězcem. Stává se z něj `relation` se skutečnou kardinalitou a strukturovaným spojením nad *atributy*, které nástroje umějí rozluštit:

```ttr
def relation artikl_produkt {
    description: "Artikl patří pod nadřazený produkt.",
    from: er.entity.artikl,
    to: billing.products.er.entity.produkt,
    cardinality: { from: "0..*", to: "0..1" },
    join: [{ from: er.entity.artikl.id_produktu, to: billing.products.er.entity.produkt.id_produktu }]
}
```

## „Ale to je víc psaní“

U nejmenších modelů ano. Mějte na paměti dvě věci.

Zaprvé, to rozdělení vám kupuje správnost. V YAML si nikdo nevšimne, že se `QZBOZI_DF.IDZBOZI` přejmenoval, že si dvě entity nárokují stejnou tabulku nebo že `join` odkazuje na zrušený sloupec. V TTR je každý z těchto případů diagnostikou ve vašem editoru ještě před commitem — o to přesně jde, viz [Práce ve VS Code](13-vscode.md).

Zadruhé, TTR má **zkrácený zápis** pro běžný případ, kdy se jedna entita mapuje čistě na jednu tabulku a jeden atribut na jeden sloupec. Mapování můžete nechat inline na atributu, podobně jako to dělal YAML, místo psaní samostatných definic `map`:

```ttr
schema er namespace entity

def entity artikl {
    nameAttribute: název_artiklu,
    mapping: { target: { table: db.dbo.QZBOZI_DF } },
    attributes: [
        def attribute id_artiklu    { type: int, isKey: true, mapping: { target: { column: db.dbo.QZBOZI_DF.IDZBOZI } } },
        def attribute kód_artiklu   { type: text, optional: true, mapping: KOD_ZBOZI },
        def attribute název_artiklu { type: text, optional: true, mapping: NAZEV_ZBOZI }
    ]
}
```

To je nejbližší obdoba YAML stylu: tabulka sedí na entitě a každý atribut si rovnou pojmenuje svůj sloupec. K samostatnému schématu `map` saháte teprve tehdy, když je mapování složitější než jedna ku jedné. Oba zápisy popisuje [Mapování](08-mapovani.md), které záměrně začíná tímto jednoduchým inline případem, než ukáže obecný.

## Překlad položku po položce

| Starší YAML | TTR |
|---|---|
| `entities:` (nejvyšší úroveň) | jedna `def entity` na entitu, ve schématu `er` |
| `table: "QZBOZI_DF"` | `er2db_entity … target: { table: db.dbo.QZBOZI_DF }` (nebo inline `mapping`) |
| `entity_type: master` | `roles: [master]` — viz [CNC role](09-cnc-role.md) |
| `name_column:` / `code_column:` | `nameAttribute:` / `codeAttribute:` |
| `name:` u sloupce | název atributu (`def attribute id_artiklu { … }`) |
| `column:` u sloupce | `er2db_attribute … target: { column: … }` (nebo inline `mapping`) |
| `type:` u sloupce | `type:` na atributu a/nebo sloupci |
| `primary_key: true` | `isKey: true` |
| `searchable: true` | `search { searchable: true }` — viz [Referenční příručka](14-reference.md) |
| `relationships:` s `join: "A.x = B.y"` | `def relation` se strukturovaným `join: [{ from: …, to: … }]` |
| `aliases:` | `aliases: [...]` na entitě |

Informace jsou stejné. Mění se to, že TTR ví, co každá část *znamená*, takže ji editor umí kontrolovat, procházet a vykreslit.
