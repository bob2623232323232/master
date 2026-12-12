# Top Payer (Fabric, Minecraft 1.21.11)

Shows who paid you the most, with their head and the amount.

## Get the jar
1. Make a new GitHub repository.
2. Upload everything in this folder, including `.github/workflows/build.yml`.
3. Open the **Actions** tab, open the latest **build** run, and download **top-payer-jar**.
4. Unzip it and put `top-payer-1.0.0.jar` in your `mods` folder, with Fabric API.

## Use it
Type `/toppayer` in game. Drag the box anywhere, or press a corner button.

## If a payment is not picked up
Open `config/toppayer.json` and add your server's message to `patterns`, using `{name}` and `{amount}`.
For example: `"[Pay] {name} sent you {amount}"`. Restart the game after editing.
