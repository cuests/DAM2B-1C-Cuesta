# Pràctica 1C - Contactes

**Alumne:** Cuesta (DAM2B)
**Mòdul:** 0489 Programació Multimèdia i Dispositius Mòbils

## Descripció

App d'Android que mostra una agenda de contactes carregada d'Internet
(https://jsonplaceholder.typicode.com/users). Si no hi ha connexió es carrega la còpia local
de `assets/contactes.json` i surt un avís.

- Pantalla principal: llista amb RecyclerView, cercador per nom, ciutat o correu, botó
  Actualitza i favorits.
- Pantalla de detall: foto, dades del contacte i sis botons (Trucar, Escriu, Mapa, Web,
  Alarma i Galeria) que obren altres apps amb Intents implícits.
- Notificació amb el nombre de contactes quan s'acaba de carregar la llista (es demana el
  permís després de carregar).
- Traduïda al català, castellà i anglès, i amb tema clar i fosc.

Les dades es comparteixen entre les dues pantalles amb un `object` (`ContactesRepository`) i
l'Intent només passa l'id del contacte.

## Com executar-la

1. Obrir la carpeta del projecte amb Android Studio (`File > Open`).
2. Esperar que acabi el Gradle Sync.
3. Triar un emulador o un mòbil i prémer Run.

També es pot compilar des de la terminal amb `./gradlew assembleDebug`.

## Proves fetes

Les he fet a l'emulador Pixel 7. Totes han anat bé:

| Prova | Resultat |
|---|---|
| Obrir l'app amb connexió | Surten 10 contactes |
| Prémer Actualitza | Torna a carregar la llista |
| Sense xarxa + Actualitza | Dades locals i avís taronja |
| Cercar "Barcelona" (dades locals) | Marta Ferrer, Anna Sala i Clara Vidal |
| Cercar una cosa que no hi és | "Cap contacte coincideix amb la cerca" |
| Marcar favorit, obrir la fitxa i tornar | El favorit es manté |
| Botons Trucar, Escriu, Mapa, Web, Alarma | S'obre l'app corresponent |
| Galeria | La foto surt a la fitxa i es manté durant la sessió |
| Denegar el permís de notificacions | Surt un Toast i l'app segueix funcionant |
| Castellà / anglès / tema fosc | Tot es veu bé |

L'informe amb les captures és a [informe/informe-prac1c.pdf](informe/informe-prac1c.pdf).
