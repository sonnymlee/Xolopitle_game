extends Control

@onready var contenedor: GridContainer = $ContenedorPuntajes # Asegúrate que se llame así
@onready var btn_volver: Button = $VolverBtn
@onready var btn_salir: Button = $SalirBtn

func _ready() -> void:
	# Conectamos los botones por código, sin importar lo que diga el editor
	btn_volver.pressed.connect(_on_btn_volver_pressed)
	btn_salir.pressed.connect(_on_btn_salir_pressed)
		
	if Global.lista_puntajes.is_empty():
		var label_vacio = Label.new()
		label_vacio.text = "Aún no hay puntajes guardados."
		label_vacio.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		contenedor.add_child(label_vacio)
		return
		
	# 2. Crear las 3 columnas por cada puntaje
	for i in range(Global.lista_puntajes.size()):
		var registro = Global.lista_puntajes[i]
		
		# Columna 1: Posición
		var lbl_pos = Label.new()
		lbl_pos.text = str(i + 1)
		lbl_pos.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_pos)
		contenedor.add_child(lbl_pos)
		
		# Columna 2: Nombre
		var lbl_nombre = Label.new()
		lbl_nombre.text = registro["nombre"]
		lbl_nombre.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_nombre)
		contenedor.add_child(lbl_nombre)
		
		# Columna 3: Puntaje
		var lbl_puntos = Label.new()
		lbl_puntos.text = str(registro["puntos"])
		lbl_puntos.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_puntos)
		contenedor.add_child(lbl_puntos)

# Función auxiliar para aplicar el color y tamaño de letra
func configurar_estilo(label: Label) -> void:
	label.add_theme_color_override("font_color", Color.GREEN)
	# ¡AQUÍ CAMBIAS EL TAMAÑO DE LA LETRA!
	label.add_theme_font_size_override("font_size", 9) 

func _on_btn_volver_pressed() -> void:
	# Pon aquí la ruta a tu menú principal o al juego
	print("¡Hice clic en Volver!") # <--- AÑADE ESTO
	get_tree().change_scene_to_file("res://scenes/test.tscn")

func _on_btn_salir_pressed() -> void:
	# En lugar de get_tree().quit(), cambiamos a la escena del menú
	print("¡Hice clic en Salir!") # <--- AÑADE ESTO
	get_tree().change_scene_to_file("res://scenes/MenuInicio.tscn")


func _on_volver_btn_pressed() -> void:
	pass # Replace with function body.


func _on_salir_btn_pressed() -> void:
	pass # Replace with function body.
