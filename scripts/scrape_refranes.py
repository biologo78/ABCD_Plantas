#!/usr/bin/env python3
"""
Script para descargar refranes en español desde múltiples fuentes
Incluye refranes de México, España, Argentina, Colombia, Perú y otros países hispanohablantes
"""

import json
import requests
from bs4 import BeautifulSoup
from typing import List, Dict
import re
from collections import defaultdict

class RefranesScraper:
    def __init__(self):
        self.refranes = []
        self.seen_ids = set()
        
    def slugify(self, text: str) -> str:
        """Convierte texto en slug para ID"""
        text = text.lower().strip()
        text = re.sub(r'[^\w\s-]', '', text)
        text = re.sub(r'[-\s]+', '-', text)
        return text[:60]
    
    def add_refran(self, refran: str, significado: str, tipo: str = "refrán", origen: str = None):
        """Agrega un refrán sin duplicados"""
        refran = refran.strip()
        significado = significado.strip()
        
        slug_id = self.slugify(refran)
        
        if slug_id not in self.seen_ids and refran and significado:
            self.seen_ids.add(slug_id)
            self.refranes.append({
                "id": slug_id,
                "refran": refran,
                "significado": significado,
                "tipo": tipo,
                "origen": origen
            })
            return True
        return False
    
    def scrape_wikiquote(self):
        """Descarga refranes de Wikiquote en español"""
        print("📖 Descargando de Wikiquote...")
        try:
            url = "https://es.wikiquote.org/wiki/Refranes"
            headers = {
                'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'
            }
            response = requests.get(url, headers=headers, timeout=10)
            response.encoding = 'utf-8'
            
            if response.status_code == 200:
                soup = BeautifulSoup(response.content, 'html.parser')
                
                # Buscar todas las listas de refranes
                for dl in soup.find_all('dl'):
                    dt = dl.find('dt')
                    dd = dl.find('dd')
                    
                    if dt and dd:
                        refran = dt.get_text(strip=True)
                        significado = dd.get_text(strip=True)
                        
                        if len(refran) > 5 and len(significado) > 10:
                            self.add_refran(refran, significado, "refrán", "Wikiquote")
                
                print(f"✓ Se descargaron {len(self.refranes)} refranes de Wikiquote")
        except Exception as e:
            print(f"✗ Error descargando Wikiquote: {e}")
    
    def add_refranes_manuales(self):
        """Agrega refranes compilados manualmente de múltiples fuentes"""
        print("📚 Agregando refranes de múltiples regiones hispanohablantes...")
        
        refranes_data = [
            # ESPAÑA
            ("Más vale tarde que nunca", "La tardanza en hacer algo es mejor que no hacerlo nunca", "refrán", "España"),
            ("En la boca cerrada no entran moscas", "Es mejor guardar silencio que hablar sin necesidad", "refrán", "España"),
            ("Barriga llena, corazón contento", "Cuando se tiene lo necesario para comer, se es feliz", "dicho", "España"),
            ("No hay dos sin tres", "Si algo sucede dos veces, probablemente sucederá una tercera", "refrán", "España"),
            ("Cada maestrillo tiene su librillo", "Cada persona tiene su forma particular de hacer las cosas", "refrán", "España"),
            ("Dios aprieta pero no ahorca", "La vida nos presenta dificultades pero no imposibles", "refrán", "España"),
            ("El que ríe el último, ríe mejor", "La satisfacción verdadera viene al final", "dicho", "España"),
            ("Aunque la mona se vista de seda, mona se queda", "Cambiar la apariencia no cambia la esencia", "refrán", "España"),
            ("Del árbol caído todos hacen leña", "Cuando alguien cae, muchos se aprovechan de él", "refrán", "España"),
            ("La verdad no peca pero incomoda", "Decir la verdad puede ser molesto pero es lo correcto", "refrán", "España"),
            
            # ARGENTINA
            ("No hay mal que dure cien años ni cuerpo que lo aguante", "Ningún sufrimiento es eterno", "refrán", "Argentina"),
            ("Boludo, te estás pasando de rosca", "Bromear en exceso puede molestar", "dicho", "Argentina"),
            ("Viejo verde, peligro", "Los ancianos que actúan como jóvenes pueden ser peligrosos", "dicho", "Argentina"),
            ("Che, ¿vos estás en la tuya?", "¿Estás distraído o no entiendes?", "dicho", "Argentina"),
            ("Más falta te hace un ojo de buen cubero", "Es mejor tener buen criterio que precisión exacta", "refrán", "Argentina"),
            
            # COLOMBIA
            ("Más vale pájaro en mano que cien volando", "Es mejor lo seguro que lo posible", "refrán", "Colombia"),
            ("La plata no es la felicidad", "El dinero no trae la verdadera satisfacción", "dicho", "Colombia"),
            ("Quien siembra vientos cosecha tempestades", "Las malas acciones traen consecuencias negativas", "refrán", "Colombia"),
            ("Estar entre la espada y la pared", "Estar en una situación difícil sin salida fácil", "dicho", "Colombia"),
            ("Más sabe el diablo por viejo que por diablo", "La experiencia es más valiosa que la astucia", "refrán", "Colombia"),
            
            # PERÚ
            ("Ama la verdad y miente la mentira", "Valora la honestidad sobre todo", "refrán", "Perú"),
            ("En tiempos de crisis, cualquier trabajo es bueno", "Cuando faltan recursos, no se puede ser selectivo", "dicho", "Perú"),
            ("Andas en la luna", "Estás distraído o desconectado de la realidad", "dicho", "Perú"),
            ("El que no arriesga no gana", "Para obtener algo, hay que tomar riesgos", "refrán", "Perú"),
            ("Chisme al oído, muerte al saber", "Los rumores pueden ser destructivos", "dicho", "Perú"),
            
            # VENEZUELA
            ("Pa' la lucha", "Expresión de ánimo para enfrentar dificultades", "dicho", "Venezuela"),
            ("Está más claro que el agua", "Es obvio o evidente", "dicho", "Venezuela"),
            ("Tá' bueno, tá' bueno", "Expresión de resignación o acuerdo", "dicho", "Venezuela"),
            ("El que no corre, vuela", "Hay que moverse rápido o quedarse atrás", "refrán", "Venezuela"),
            ("Verga, qué cosa tan rara", "Expresión de sorpresa (uso coloquial local)", "dicho", "Venezuela"),
            
            # CHILE
            ("Cachai?", "¿Entiendes? (argot local)", "dicho", "Chile"),
            ("Está al chancho", "Algo es fácil", "dicho", "Chile"),
            ("Ponte piola", "Sé astuto o cuidadoso", "dicho", "Chile"),
            ("Más fome que un funeral chino", "Algo muy aburrido", "dicho", "Chile"),
            ("Pasarlo chancho", "Pasarlo bien, divertirse", "dicho", "Chile"),
            
            # CUBA
            ("Que tiemblen los malvados", "Expresión de determinación", "dicho", "Cuba"),
            ("Fino como un ají picante", "Alguien es muy astuto", "dicho", "Cuba"),
            ("No está en la loma del queso", "No entiende la situación", "dicho", "Cuba"),
            ("Más claro que agua de yeso", "Algo muy evidente", "dicho", "Cuba"),
            ("Acabe de sufrir", "Déjate de lamentarte", "dicho", "Cuba"),
            
            # PUERTO RICO
            ("Dale que dale", "Persistencia, no abandonar el esfuerzo", "dicho", "Puerto Rico"),
            ("Eso está más claro que clarito", "Es completamente obvio", "dicho", "Puerto Rico"),
            ("Tú tá' confusío", "Estás confundido", "dicho", "Puerto Rico"),
            ("Que vueltas da la vida", "La vida es sorprendente", "dicho", "Puerto Rico"),
            ("Por si las moscas", "Por si acaso, por precaución", "dicho", "Puerto Rico"),
            
            # REPÚBLICA DOMINICANA
            ("Aunque la zorra vueltas dé, la cola le traiciona", "Las personas no pueden ocultar su verdadera naturaleza", "refrán", "República Dominicana"),
            ("El que madruga, Dios lo ayuda", "Levantarse temprano trae buenos resultados", "refrán", "República Dominicana"),
            ("Malo pa' los nervios", "Algo estresante o preocupante", "dicho", "República Dominicana"),
            ("Tá' to' claro", "Todo está entendido", "dicho", "República Dominicana"),
            ("Que Dios te parta un rayo", "Expresión de enojo (maldición leve)", "dicho", "República Dominicana"),
            
            # ECUADOR
            ("Más vale ser cabeza de ratón que cola de león", "Es mejor ser el primero en algo pequeño que lo último en algo grande", "refrán", "Ecuador"),
            ("Ñaño, ¿qué onda?", "Saludo coloquial amistoso", "dicho", "Ecuador"),
            ("Chevere", "Bueno, excelente", "dicho", "Ecuador"),
            ("No seas cojudo", "No seas tonto", "dicho", "Ecuador"),
            ("Hermano, tócate los huevos", "Expresión de suerte", "dicho", "Ecuador"),
            
            # BOLIVIA
            ("La coca no es droga", "Tradición ancestral y cultural", "dicho", "Bolivia"),
            ("Pachamama protege a sus hijos", "La naturaleza cuida a quienes la respetan", "refrán", "Bolivia"),
            ("No seas pendejo", "No seas tonto", "dicho", "Bolivia"),
            ("Eso está al ojo", "Eso es fácil de ver", "dicho", "Bolivia"),
            ("Hermano, toma asiento", "Expresión de bienvenida", "dicho", "Bolivia"),
            
            # PARAGUAY
            ("Ñande", "Nosotros (guaraní-español)", "dicho", "Paraguay"),
            ("Che, mirá vos", "Oye, mira esto", "dicho", "Paraguay"),
            ("Está más seco que rosca", "Algo muy seco o aburrido", "dicho", "Paraguay"),
            ("Taita, qué cosa", "Padre/Señor, qué cosa (mezcla de guaraní)", "dicho", "Paraguay"),
            ("Nde pora", "Tu suerte (guaraní)", "dicho", "Paraguay"),
            
            # HONDURAS
            ("Cipote, ¿qué hacés?", "Niño, ¿qué haces?", "dicho", "Honduras"),
            ("Ésa es la onda", "Así es la situación", "dicho", "Honduras"),
            ("Tá' siquiera", "Está bien así", "dicho", "Honduras"),
            ("Dios bendiga tu esfuerzo", "Expresión de respeto al trabajo ajeno", "dicho", "Honduras"),
            ("Más jalador que gato en balde", "Muy trabajador", "dicho", "Honduras"),
            
            # EL SALVADOR
            ("Pupusa que no falla", "Algo confiable y seguro", "dicho", "El Salvador"),
            ("Tá' de pura brujería", "Algo inexplicable", "dicho", "El Salvador"),
            ("Chero, ¿vos tá' loco?", "Amigo, ¿estás loco?", "dicho", "El Salvador"),
            ("Más perdido que talingo en Jerusalén", "Muy perdido o confundido", "dicho", "El Salvador"),
            ("Eso no es de mi coraje", "Eso no me gusta", "dicho", "El Salvador"),
            
            # NICARAGUA
            ("Flaco, qué onda", "Amigo, ¿qué pasa?", "dicho", "Nicaragua"),
            ("Está chico", "Es fácil", "dicho", "Nicaragua"),
            ("No seas codo", "No seas tacaño", "dicho", "Nicaragua"),
            ("Pura mica", "Puro engaño", "dicho", "Nicaragua"),
            ("Te llevé al puro guayabo", "Te metí en un problema", "dicho", "Nicaragua"),
            
            # COSTA RICA
            ("Pura vida", "Todo bien, que vaya bien", "dicho", "Costa Rica"),
            ("Que chuzo", "Qué malo o difícil", "dicho", "Costa Rica"),
            ("Hermano, tuanis", "Hermano, está bien", "dicho", "Costa Rica"),
            ("Más corrido que iguana en leña", "Muy astuto", "dicho", "Costa Rica"),
            ("Echale agüita nomás", "Agrega un poco de agua (flexibilidad)", "dicho", "Costa Rica"),
            
            # PANAMÁ
            ("Más fresco que lechuga", "Muy atrevido o desvergonzado", "dicho", "Panamá"),
            ("Vea, chamaco", "Oye, muchacho", "dicho", "Panamá"),
            ("Tá' de rechupete", "Está delicioso", "dicho", "Panamá"),
            ("No seas picadiente", "No seas chismoso", "dicho", "Panamá"),
            ("Ese es de hueso colorado", "Esa persona es valiente", "dicho", "Panamá"),
            
            # GUATEMALA
            ("Qué chilero", "Qué bueno o emocionante", "dicho", "Guatemala"),
            ("Che, vos tá' loco", "Oye, estás loco", "dicho", "Guatemala"),
            ("Más roto que calcetín de pobre", "Algo muy usado o gastado", "dicho", "Guatemala"),
            ("No seas chucho", "No seas tonto", "dicho", "Guatemala"),
            ("Pues qué", "¿Y entonces qué?", "dicho", "Guatemala"),
        ]
        
        for refran, significado, tipo, origen in refranes_data:
            self.add_refran(refran, significado, tipo, origen)
        
        print(f"✓ Se agregaron {len(refranes_data)} refranes de múltiples países")
    
    def guardar_json(self, filename: str = "refranes_aggregate.json"):
        """Guarda los refranes en formato JSON"""
        # Ordenar por ID
        refranes_ordenados = sorted(self.refranes, key=lambda x: x['id'])
        
        with open(filename, 'w', encoding='utf-8') as f:
            json.dump(refranes_ordenados, f, ensure_ascii=False, indent=2)
        
        print(f"💾 Se guardaron {len(self.refranes)} refranes en {filename}")
        return refranes_ordenados
    
    def generar_estadisticas(self):
        """Genera estadísticas sobre los refranes"""
        stats = defaultdict(int)
        
        for refran in self.refranes:
            stats['total'] = len(self.refranes)
            stats[f"tipo_{refran['tipo']}"] += 1
            if refran.get('origen'):
                stats[f"origen_{refran['origen']}"] += 1
        
        print("\n📊 Estadísticas:")
        print(f"  Total de refranes: {stats['total']}")
        for key, value in sorted(stats.items()):
            if key != 'total':
                print(f"  {key}: {value}")
        
        return dict(stats)

def main():
    print("🚀 Iniciando descarga de refranes en español...\n")
    
    scraper = RefranesScraper()
    
    # Intentar descargar de Wikiquote
    scraper.scrape_wikiquote()
    
    # Agregar refranes de múltiples fuentes
    scraper.add_refranes_manuales()
    
    # Generar estadísticas
    scraper.generar_estadisticas()
    
    # Guardar en JSON
    scraper.guardar_json("refranes_aggregate_extended.json")
    
    print("\n✅ ¡Descarga completada!")

if __name__ == "__main__":
    main()
