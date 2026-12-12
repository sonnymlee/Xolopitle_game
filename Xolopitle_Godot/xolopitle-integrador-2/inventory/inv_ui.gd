extends Control

@onready var inv: Inv = preload("res://inventory/PlayerInv.tres")
@onready var slots: Array = $FondoInventario/ContenedorSlots.get_children()

var is_open := false

func _ready() -> void:
	inv.update.connect(update_slots)
	update_slots()
	close()

func update_slots() -> void:
	for i in range(min(inv.slots.size(), slots.size())):
		slots[i].update(inv.slots[i])

func _process(_delta: float) -> void:
	if Input.is_action_just_pressed("i"):
		if is_open:
			close()
		else:
			open()

func open() -> void:
	visible = true
	is_open = true

func close() -> void:
	visible = false
	is_open = false
