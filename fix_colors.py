import os

files = [
    "app/src/main/java/com/ujereading/app/ui/screens/GameScreen.kt",
    "app/src/main/java/com/ujereading/app/ui/screens/SocialScreen.kt"
]

def replace_colors(content):
    # Backgrounds
    content = content.replace("Color(0xFF2C1F17)", "MaterialTheme.colorScheme.background")
    content = content.replace("Color(0xFF3D2E24)", "MaterialTheme.colorScheme.surfaceVariant")
    content = content.replace("Color(0xFF4A3728)", "MaterialTheme.colorScheme.surface")
    
    # Specific colors
    content = content.replace("color = Color.White", "color = MaterialTheme.colorScheme.onSurface")
    content = content.replace("tint = Color.White", "tint = MaterialTheme.colorScheme.onSurface")
    content = content.replace("Color.White.copy", "MaterialTheme.colorScheme.onSurface.copy")
    
    # Replace other general Color.White safely without replacing onPrimary usages if they exist
    # If there are any stray Color.White, left as is or replace
    # We will replace them but maybe skip some? Let's aggressively replace Color.White
    content = content.replace("Color.White", "MaterialTheme.colorScheme.onSurface")
    
    # HighlightLatte -> Primary
    content = content.replace("HighlightLatte", "MaterialTheme.colorScheme.primary")
    
    # Fix the issue where tint = MaterialTheme.colorScheme.background inside primary background
    # Specifically line 208 in GameScreen: tint = Color(0xFF2C1F17) was turned into background
    # Let's fix that manually or fix it after.
    
    return content

for f in files:
    with open(f, 'r') as file:
        content = file.read()
    
    new_content = replace_colors(content)
    
    with open(f, 'w') as file:
        file.write(new_content)

print("Replacement complete")
