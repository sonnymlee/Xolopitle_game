extends Control

@onready var fondo_principal: Sprite2D = $FondoPrincipal
@onready var fondo_opciones: TextureRect = $FondoOpciones
@onready var panel_principal: VBoxContainer = $PanelPrincipal
@onready var panel_opciones: VBoxContainer = $PanelOpciones

@onready var btn_jugar: Button = $PanelPrincipal/BtnJugar
@onready var btn_marcadores: Button = $PanelPrincipal/BtnMarcadores
@onready var btn_opciones: Button = $PanelPrincipal/BtnOpciones
@onready var btn_salir: Button = $PanelPrincipal/BtnSalir

@onready var slider_musica: HSlider = $PanelOpciones/HSliderMusica
@onready var slider_sfx: HSlider = $PanelOpciones/HSliderSFX
@onready var check_pantalla_completa: CheckButton = $PanelOpciones/CheckPantallaCompleta
@onready var btn_volver: Button = $PanelOpciones/BtnVolver

var bus_musica: int
var bus_sfx: int

func _ready() -> void:
	AudioManager.reproducir_musica("menu")

	panel_principal.visible = true
	panel_opciones.visible = false
	fondo_principal.visible = true
	fondo_opciones.visible = false

	bus_musica = AudioServer.get_bus_index("Musica")
	bus_sfx = AudioServer.get_bus_index("SFX")

	slider_musica.value = db_to_linear(AudioServer.get_bus_volume_db(bus_musica))
	slider_sfx.value = db_to_linear(AudioServer.get_bus_volume_db(bus_sfx))
	check_pantalla_completa.button_pressed = Global.es_pantalla_completa()

	btn_jugar.pressed.connect(_on_jugar_pressed)
	btn_marcadores.pressed.connect(_on_marcadores_pressed)
	btn_opciones.pressed.connect(_on_opciones_pressed)
	btn_salir.pressed.connect(_on_salir_pressed)
	btn_volver.pressed.connect(_on_volver_pressed)

	slider_musica.value_changed.connect(_on_musica_changed)
	slider_sfx.value_changed.connect(_on_sfx_changed)
	check_pantalla_completa.toggled.connect(_on_pantalla_completa_toggled)
	Global.pantalla_completa_cambiada.connect(_on_pantalla_completa_cambiada)

func _on_jugar_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/niveles/test.tscn")

func _on_marcadores_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/ui/Leaderboard.tscn")

func _on_opciones_pressed() -> void:
	panel_principal.visible = false
	fondo_principal.visible = false
	panel_opciones.visible = true
	fondo_opciones.visible = true

func _on_volver_pressed() -> void:
	panel_opciones.visible = false
	fondo_opciones.visible = false
	panel_principal.visible = true
	fondo_principal.visible = true

func _on_salir_pressed() -> void:
	get_tree().quit()

func _on_musica_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_musica, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_musica, valor <= 0.0)

func _on_sfx_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_sfx, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_sfx, valor <= 0.0)

func _on_pantalla_completa_toggled(activa: bool) -> void:
	Global.activar_pantalla_completa(activa)

func _on_pantalla_completa_cambiada(activa: bool) -> void:
	check_pantalla_completa.set_pressed_no_signal(activa)
