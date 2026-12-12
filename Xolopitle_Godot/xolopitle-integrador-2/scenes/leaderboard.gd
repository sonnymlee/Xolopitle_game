extends Control

@onready var contenedor: VBoxContainer = $ContenedorPuntajes # Asegúrate de que se llame así
@onready var btn_volver: Button = $VolverBtn # Asegúrate de que se llame así

func _ready() -> void:
	# Cargamos los puntajes guardados en el Global
	Global.cargar_puntajes()
	
	# Si está vacío, mostramos un mensaje
	if Global.lista_puntajes.is_empty():
		var label_vacio = Label.new()
		label_vacio.text = "Aún no hay puntajes guardados."
		label_vacio.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		contenedor.add_child(label_vacio)
		return
		
	# Creamos un Label por cada puntaje en la lista
	var posicion = 1
	for registro in Global.lista_puntajes:
		var label = Label.new()
		# Formato: 1. NOMBRE ...... 500 pts
		label.text = "%d. %s ........ %d pts" % [posicion, registro["nombre"], registro["puntos"]]
		label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		
		# Aquí puedes ponerle estilo (color verde, fuente, etc.)
		label.add_theme_color_override("font_color", Color.GREEN)
		
		contenedor.add_child(label)
		posicion += 1

# Conecta la señal "pressed" de tu botón a esta función
func _on_btn_volver_pressed() -> void:
	# Cambia esto por la escena de tu Menú Principal
	get_tree().change_scene_to_file("res://scenes/menu_principal.tscn")
