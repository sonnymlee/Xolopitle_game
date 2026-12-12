extends Control

@onready var fondo_leaderboard: Sprite2D = $FondoLeaderboard
@onready var panel_puntajes: Control = $PanelPuntajes
@onready var label_titulo: Label = $PanelPuntajes/LabelTitulo
@onready var contenedor_puntajes: GridContainer = $PanelPuntajes/ContenedorPuntajes

@onready var panel_botones: HBoxContainer = $PanelBotones
@onready var btn_reintentar: Button = $PanelBotones/BtnReintentar
@onready var btn_salir: Button = $PanelBotones/BtnSalir

func _ready() -> void:
	AudioManager.reproducir_musica("victoria")
	btn_reintentar.pressed.connect(_on_reintentar_pressed)
	btn_salir.pressed.connect(_on_salir_pressed)
	_mostrar_puntajes()

func _mostrar_puntajes() -> void:
	# Borrar textos anteriores inmediatamente para reconstruir la tabla limpia
	for hijo in contenedor_puntajes.get_children():
		hijo.free()

	if Global.lista_puntajes.is_empty():
		var label_vacio := Label.new()
		label_vacio.text = "Aún no hay puntajes guardados."
		label_vacio.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		contenedor_puntajes.add_child(label_vacio)
		return

	# Crear las 3 columnas (Posición, Nombre, Puntaje) por cada registro
	for i in range(Global.lista_puntajes.size()):
		var registro = Global.lista_puntajes[i]

		var lbl_pos := Label.new()
		lbl_pos.text = str(i + 1)
		lbl_pos.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_pos)
		contenedor_puntajes.add_child(lbl_pos)

		var lbl_nombre := Label.new()
		lbl_nombre.text = registro["nombre"]
		lbl_nombre.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_nombre)
		contenedor_puntajes.add_child(lbl_nombre)

		var lbl_puntos := Label.new()
		lbl_puntos.text = str(registro["puntos"])
		lbl_puntos.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		configurar_estilo(lbl_puntos)
		contenedor_puntajes.add_child(lbl_puntos)

func configurar_estilo(label: Label) -> void:
	label.add_theme_color_override("font_color", Color.GREEN)
	label.add_theme_font_size_override("font_size", 9)

func _on_reintentar_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/niveles/test.tscn")

func _on_salir_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/ui/MenuInicio.tscn")
