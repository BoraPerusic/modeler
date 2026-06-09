# Balíčky a importy

Reálný model přeroste jediný soubor. TTR organizuje větší modely do **balíčků** — složek souvisejících definic — a umožní jednomu balíčku odkazovat na jiný přes **importy**. Tato stránka vysvětluje rozvržení projektu, jak se tvoří názvy a jaká jsou pravidla pro rozluštění reference.

## Kořen projektu: `modeler.toml`

Projekt je strom složek se souborem `modeler.toml` na vrcholu. Ten soubor značí **kořen**; vše pod ním je součástí modelu. Minimální manifest:

```toml
[project]
name = "df-erp-mini"

[language]
preferred = "cs"

[schemas]
declared = ["db", "er", "map"]
namespaces = { db = "dbo", er = "entity", map = "er2db" }

[stock]
load = ["cnc-roles"]

[lint]
strict = false
require-descriptions = false
```

- **`[schemas] declared`** vyjmenovává schémata, která projekt používá, a `namespaces` nastavuje výchozí jmenný prostor pro každé z nich — proto píšete `schema db namespace dbo` a objekty přistanou na `db.dbo.…`.
- **`[stock] load`** zatahuje standardní slovníky; `cnc-roles` vám dá `fact`, `dimension` a zbytek (viz [CNC role](09-cnc-role.md)).
- **`[lint]`** ladí přísnost kontroly — například zda musí mít každý objekt `description`.

## Balíček = složka

Balíček souboru je jeho cesta ve složkách pod kořenem, oddělená tečkami. V ukázkovém modelu:

```
df-erp-mini/
  modeler.toml
  billing/
    invoicing/
      artikl.ttr          → package billing.invoicing
      subjekt.ttr         → package billing.invoicing
      db.ttr              → package billing.invoicing
      map.ttr             → package billing.invoicing
      er.ttr              → package billing.invoicing
    products/
      produkt.ttr         → package billing.products
      podprodukt.ttr      → package billing.products
  graphs/
    all_er.ttrg
```

Každý soubor deklaruje balíček, do kterého patří, jako svůj první řádek, a musí odpovídat složce:

```ttr
package billing.products

schema er namespace entity

def entity produkt { … }
```

Pokud se deklarovaný balíček neshoduje se složkou, je to chyba `package-declaration-mismatch` — nástroje obojí záměrně drží v souladu. Soubory v kořeni bez řádku `package` žijí ve *výchozím balíčku*, což je povolené, ale nedoporučené pro cokoli nad rychlý náčrt.

## Kvalifikované názvy, rozluštěné

Každá definice má plně kvalifikovaný název (*qname*) sestavený z její polohy:

```
billing.invoicing . er . entity . artikl
└──── balíček ─────┘   │     │       └── název definice
                       │     └── jmenný prostor
                       └── schéma
```

U vnořených objektů připojte podnázev: `billing.invoicing.er.entity.artikl.kód_artiklu` je atribut `kód_artiklu` entity `artikl`. Fyzické cesty se řídí stejným pravidlem: `billing.invoicing.db.dbo.QZBOZI_DF.IDZBOZI`.

Plně kvalifikovaný název **funguje vždy**, kdekoli, bez importu. Proto lze každou referenci napříč balíčky v příkladech napsat celou.

## Odkazování na jiné definice

Uvnitř jednoho balíčku nikdy prefix balíčku nepotřebujete — definice v témže balíčku se vidí svou kratší cestou `schéma.jmennýprostor.název`:

```ttr
// v balíčku billing.invoicing
def relation subjekt_obchodní_kanál {
    from: er.entity.subjekt,         // tentýž balíček — prefix netřeba
    to: er.entity.obchodní_kanál,
    join: [{ from: er.entity.subjekt.id_kanálu, to: er.entity.obchodní_kanál.id_kanálu }]
}
```

K dosažení *jiného* balíčku máte dvě možnosti. Napsat plnou cestu:

```ttr
// v balíčku billing.invoicing, odkaz na billing.products
to: billing.products.er.entity.produkt
```

…nebo ho jednou `import`ovat na začátku souboru a pak používat kratší cestu:

```ttr
package billing.invoicing

import billing.products.er.entity.produkt
import billing.products.er.entity.podprodukt

schema er namespace entity
```

Ukázkový model přesně tohle dělá v souboru `billing/invoicing/er.ttr`.

## Tvary importu

Jsou dva:

- **Pojmenovaný import** — `import billing.products.er.entity.produkt` zpřístupní přesně jednu definici pod její kratší cestou.
- **Hvězdičkový import** — `import billing.products.*` zpřístupní každou definici nejvyšší úrovně daného balíčku.

Hvězdičky **nejsou rekurzivní**: `import billing.*` nezahrnuje `billing.products`. Importujte každý balíček, který skutečně používáte. Standardní slovník `cnc` je importovaný automaticky, takže role import nepotřebují.

## Pořadí rozluštění

Když kontrola narazí na referenci, zkouší v tomto pořadí:

1. **Lexikální rozsah** — atribut uvnitř téže entity, sloupec uvnitř téže tabulky.
2. **Tentýž balíček** — kterákoli definice ve vlastním balíčku souboru.
3. **Pojmenované importy** — cesty zavedené přes `import a.b.c.název`.
4. **Hvězdičkové importy** — cesty zavedené přes `import a.b.*`.
5. **Automatické importy** — role `cnc.*`.
6. **Plně kvalifikovaný název** — explicitní, úplná cesta.

Pokud neodpovídá nic, dostanete `unresolved-reference`. Pokud holý název odpovídá definicím ve dvou různých hvězdičkově importovaných balíčcích, je to `ambiguous-reference` — kvalifikujte ho.

## Diagnostiky kolem importů

Nástroje drží importy poctivé, což prostý text nikdy nedokázal:

| Diagnostika | Význam |
|---|---|
| `unimported-reference` | Holá reference na balíček, který jste neimportovali. |
| `ambiguous-reference` | Holý název, který poskytují dva hvězdičkové importy. |
| `unused-import` | Import, který nic v souboru nepoužívá — lze smazat. |
| `duplicate-import` | Tentýž import napsaný dvakrát. |
| `wildcard-with-no-matches` | `import x.*`, kde `x` nemá žádné definice. |
| `circular-package-dependency` | Balíček A importuje B a B importuje A. |

Tyto kontroly udržují vícebalíčkový model průchozí: importy na začátku souboru jsou přesný, kontrolovaný seznam toho, na čem soubor závisí.

Následující stránka pokrývá soubory `.ttrg`, které tyto kvalifikované názvy používají k sestavení [kurátorovaných diagramů](11-grafy.md).
