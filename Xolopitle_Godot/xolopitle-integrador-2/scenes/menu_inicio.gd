extends Control

@onready var panel_principal: VBoxContainer = $PanelPrincipal
@onready var panel_opciones: VBoxContainer = $PanelOpciones
@onready var slider_musica: HSlider = $PanelOpciones/HSliderMusica
@onready var slider_sfx: HSlider = $PanelOpciones/HSliderSFX
@onready var fondo_nuevo: Sprite2D = $Main
@onready var fondo_opciones: CanvasItem = $FondoOpciones

var bus_musica: int
var bus_sfx: int

func _ready() -> void:
	AudioManager.reproducir_musica("menu")
	
	panel_principal.visible = true
	panel_opciones.visible = false
	fondo_nuevo.visible = true
	fondo_opciones.visible = false
	
	bus_musica = AudioServer.get_bus_index("Musica")
	bus_sfx = AudioServer.get_bus_index("SFX")
	
	slider_musica.value = db_to_linear(AudioServer.get_bus_volume_db(bus_musica))
	slider_sfx.value = db_to_linear(AudioServer.get_bus_volume_db(bus_sfx))
	
	$PanelPrincipal/BtnJugar.pressed.connect(_on_jugar_pressed)
	$PanelPrincipal/BtnMarcadores.pressed.connect(_on_marcadores_pressed) # <-- Cambia "BtnMarcadores" por el nombre exacto de tu botón
	$PanelPrincipal/BtnOpciones.pressed.connect(_on_opciones_pressed)
	$PanelPrincipal/BtnSalir.pressed.connect(_on_salir_pressed)
	$PanelOpciones/BtnVolver.pressed.connect(_on_volver_pressed)
	
	slider_musica.value_changed.connect(_on_musica_changed)
	slider_sfx.value_changed.connect(_on_sfx_changed)

func _on_jugar_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/test.tscn")

func _on_marcadores_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/Leaderboard.tscn")

func _on_opciones_pressed() -> void:
	panel_principal.visible = false
	fondo_nuevo.visible = false
	panel_opciones.visible = true
	fondo_opciones.visible = true

func _on_volver_pressed() -> void:
	panel_opciones.visible = false
	fondo_opciones.visible = false
	panel_principal.visible = true
	fondo_nuevo.visible = true

func _on_salir_pressed() -> void:
	get_tree().quit()

func _on_musica_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_musica, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_musica, valor <= 0.0)

func _on_sfx_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_sfx, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_sfx, valor <= 0.0)
