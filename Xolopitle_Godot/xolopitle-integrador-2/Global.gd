extends Node

var puntaje_actual: int = 0
var lista_puntajes: Array = []
var ruta_archivo: String = "user://puntajes.json"

# Función para guardar un nuevo puntaje
func guardar_puntaje(nombre: String, puntos: int) -> void:
	cargar_puntajes() # Primero cargamos los que ya existen
	
	# Añadimos el nuevo
	lista_puntajes.append({"nombre": nombre, "puntos": puntos})
	
	# Ordenamos de mayor a menor puntaje
	lista_puntajes.sort_custom(func(a, b): return a["puntos"] > b["puntos"])
	
	# Nos aseguramos de guardar solo el Top 10 (opcional)
	if lista_puntajes.size() > 10:
		lista_puntajes.resize(10)
		
	# Guardamos en el archivo
	var archivo = FileAccess.open(ruta_archivo, FileAccess.WRITE)
	if archivo:
		archivo.store_string(JSON.stringify(lista_puntajes))
		archivo.close()

# Función para leer los puntajes guardados
func cargar_puntajes() -> void:
	lista_puntajes.clear()
	if FileAccess.file_exists(ruta_archivo):
		var archivo = FileAccess.open(ruta_archivo, FileAccess.READ)
		if archivo:
			var data = JSON.parse_string(archivo.get_as_text())
			if data is Array:
				lista_puntajes = data
			archivo.close()
