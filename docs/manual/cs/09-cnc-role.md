# CNC role

Schéma `cnc` je malý slovník **rolí** — `fact`, `dimension`, `master`, `transaction`, `structural`, `bridge` — které klasifikují entitu podle úlohy, jakou hraje v datovém skladu. Označení entit rolemi je způsob, jak analytickým nástrojům říct „toto je něco, co měříš“ oproti „toto je něco, podle čeho krájíš“. Tato stránka dává i krátký úvod do myšlenek dimenzionálního modelování, které se za názvy skrývají, protože svět SQL je nahlas pojmenovává jen zřídka.

## Dvouminutový úvod

Analytické databáze jsou obvykle uspořádané kolem jednoduchého rozdělení:

- Některé tabulky drží **věci, které měříte** — prodeje, platby, kliky, dodávky. Jsou dlouhé, neustále rostou a plné čísel (částky, množství) a cizích klíčů. To jsou **fakta**.
- Jiné tabulky drží **věci, *podle nichž* měříte** — zákazníky, produkty, data, regiony. Jsou poměrně krátké, popisují, nepočítají, a používáte je k seskupování a filtrování. To jsou **dimenze**.

Dotaz jako „celkové prodané množství podle skupiny produktů za minulý měsíc“ čte množství z faktu a seskupuje je přes dimenze (produkt → skupina, plus datum). Rozpoznat, která entita je která, je většina dimenzionálního modelování, a TTR umožní to zaznamenat přímo rolemi místo nechat to implicitní.

## Standardní role

Když `modeler.toml` načte `cnc-roles`, je všude bez importu k dispozici šest rolí:

| Role | Význam | Příklad |
|---|---|---|
| **`fact`** | Kvantitativní, měřitelné události; granularita, kterou agregujete. | řádek prodeje |
| **`dimension`** | Popisný kontext, podle nějž seskupujete a filtrujete. | `artikl`, `produkt` |
| **`master`** | Kanonická referenční data sdílená napříč byznysem. | `subjekt` |
| **`transaction`** | Operativní záznamy na úrovni událostí. | `dobropis` |
| **`structural`** | Metadata podporující strukturu modelu, ne obchodní data. | číselníky/hierarchie |
| **`bridge`** | Řeší vztah N-k-N mezi dvěma entitami. | propojovací tabulka |

Kategorie se záměrně překrývají — entita může nést více než jednu roli. Subjekt je zároveň `master` (kanonická referenční data) i `dimension` (podle něj krájíte prodeje).

## Přiřazení rolí

Role jdou do seznamu `roles` entity jako holé názvy:

```ttr
schema er namespace entity

def entity artikl {
    description: "Evidence všech artiklů a jejich vlastností.",
    roles: [dimension],
    attributes: [ … ]
}

def entity subjekt {
    description: "Evidence zákazníků (subjektů).",
    roles: [dimension, master],
    attributes: [ … ]
}

def entity dobropis {
    description: "Evidence dobropisů.",
    roles: [transaction],
    attributes: [ … ]
}
```

To je z pohledu modeláře celá ta funkce: vyberte role, které každou entitu popisují. Názvy se rozluští na standardní definice `cnc.role.*`, takže překlep jako `roles: [dimenze]` se označí.

Pokud přicházíte od staršího YAML, sem se přesunul `entity_type`. `entity_type: master` se stává `roles: [master]`; rozdíl je v tom, že entita teď může držet více rolí místo přesně jedné.

## Čtení modelu skrz role

S přiřazenými rolemi se tvar modelu stane čitelným na první pohled. Ukázkový fakturační model je převážně z dimenzí a kmenových (master) dat: `artikl`, `produkt` a `podprodukt` jsou dimenze tvořící hierarchii zboží; `subjekt` je `master` i `dimension`; `obchodní_kanál` a `tržní_skupina` jsou dimenze; `dobropis` je `transaction`.

```
        produkt (dimension)
            ▲
            │ artikl_produkt
            │
   subjekt (master, dimension) ── subjekt_obchodní_kanál ──► obchodní_kanál (dimension) ──► tržní_skupina (dimension)
            ▲
            │
        (prodeje – faktová tabulka, kterou by reálný sklad přidal navrch)
```

V plnohodnotném skladu by nad těmito dimenzemi seděla **faktová** entita prodejů (`prodeje`) s rolí `fact` — s množstvími a částkami k sečtení a cizími klíči na artikl, subjekt a kanál. Analytik — nebo nástroj — který takový model čte, hned ví, co sčítat a podle čeho seskupovat, aniž by to musel zpětně odvozovat z velikostí tabulek a vzorců spojení.

## Definice vlastních rolí

Standardní šestice pokryje většinu potřeb, ale `cnc` je obyčejné schéma a další role si můžete definovat, když vaše organizace používá vlastní slovník:

```ttr
schema cnc

def role pomalu_se_menici_dimenze {
    description: "Dimenze, která uchovává historii změn atributů.",
    label: { cs: "Pomalu se měnící dimenze", en: "Slowly changing dimension" }
}
```

Jakmile je definovaná (a načtená), přiřazuje se jako kterákoli standardní role: `roles: [dimension, pomalu_se_menici_dimenze]`. Vlastních rolí mějte málo a dobře popsané — jejich hodnota je ve sdíleném, konzistentním významu napříč týmem.

S pojmy, fyzickými tabulkami, mapováními a rolemi na místě jsou zbývající stránky o měřítku a nástrojích: [rozdělení modelu do balíčků](10-balicky-a-importy.md), [kurátorování diagramů](11-grafy.md) a [práce v editoru](13-vscode.md).
