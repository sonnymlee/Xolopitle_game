extends Control

@onready var panel_principal: VBoxContainer = $PanelPrincipal
@onready var panel_opciones: VBoxContainer = $PanelOpciones
@onready var slider_musica: HSlider = $PanelOpciones/HSliderMusica
@onready var slider_sfx: HSlider = $PanelOpciones/HSliderSFX

var bus_musica: int
var bus_sfx: int

func _ready() -> void:
	AudioManager.reproducir_musica("menu") #
	
	panel_principal.visible = true
	panel_opciones.visible = false
	
	# Obtenemos el índice de los buses creados
	bus_musica = AudioServer.get_bus_index("Musica")
	bus_sfx = AudioServer.get_bus_index("SFX")
	
	# Sincronizamos los sliders con el volumen actual
	slider_musica.value = db_to_linear(AudioServer.get_bus_volume_db(bus_musica))
	slider_sfx.value = db_to_linear(AudioServer.get_bus_volume_db(bus_sfx))
	
	# Conexiones de botones y sliders
	$PanelPrincipal/BtnJugar.pressed.connect(_on_jugar_pressed)
	$PanelPrincipal/BtnOpciones.pressed.connect(_on_opciones_pressed)
	$PanelPrincipal/BtnSalir.pressed.connect(_on_salir_pressed)
	$PanelOpciones/BtnVolver.pressed.connect(_on_volver_pressed)
	
	slider_musica.value_changed.connect(_on_musica_changed)
	slider_sfx.value_changed.connect(_on_sfx_changed)

func _on_jugar_pressed() -> void:
	get_tree().change_scene_to_file("res://scenes/test.tscn")

func _on_opciones_pressed() -> void:
	panel_principal.visible = false
	panel_opciones.visible = true

func _on_volver_pressed() -> void:
	panel_opciones.visible = false
	panel_principal.visible = true

func _on_salir_pressed() -> void:
	get_tree().quit()

func _on_musica_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_musica, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_musica, valor <= 0.0)

func _on_sfx_changed(valor: float) -> void:
	AudioServer.set_bus_volume_db(bus_sfx, linear_to_db(valor))
	AudioServer.set_bus_mute(bus_sfx, valor <= 0.0)
