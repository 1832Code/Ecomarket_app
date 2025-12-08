import { useState, useEffect } from "react";
import { Button } from "./ui/button";
import { Input } from "./ui/input";
import { Label } from "./ui/label";
import { Card } from "./ui/card";
import { Textarea } from "./ui/textarea";
import { ChevronLeft } from "lucide-react";
import { API_URL } from "../config";

interface ProductFormProps {
    onNavigate: (page: string) => void;
    productId?: number;
}

export function ProductForm({ onNavigate, productId }: ProductFormProps) {
    const [formData, setFormData] = useState({
        nombreProducto: "",
        descripcion: "",
        precio: "",
        stock: "",
        imagenPrincipal: "",
        categoriaId: "1", // Default to Alimentación
        esOrganico: false,
        esVegano: false,
        peso: "",
        unidadMedida: "kg"
    });

    useEffect(() => {
        if (productId) {
            fetchProduct(productId);
        }
    }, [productId]);

    const fetchProduct = async (id: number) => {
        try {
            const token = localStorage.getItem("token");
            const response = await fetch(`http://localhost:8080/api/productos/${id}`, {
                headers: { Authorization: `Bearer ${token}` }
            });
            if (response.ok) {
                const data = await response.json();
                setFormData({
                    nombreProducto: data.nombreProducto,
                    descripcion: data.descripcion,
                    precio: data.precio,
                    stock: data.stock,
                    imagenPrincipal: data.imagenPrincipal,
                    categoriaId: "1", // Backend doesn't return ID directly in response DTO easily without mapping back, assuming 1 for now or need to fix DTO
                    esOrganico: data.esOrganico,
                    esVegano: data.esVegano,
                    peso: data.peso,
                    unidadMedida: data.unidadMedida
                });
            }
        } catch (error) {
            console.error("Error fetching product:", error);
        }
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const token = localStorage.getItem("token");
            const url = productId
                ? `${API_URL}/productos/${productId}`
                : `${API_URL}/productos`;

            const method = productId ? "PUT" : "POST";

            const response = await fetch(url, {
                method,
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({
                    ...formData,
                    precio: parseFloat(formData.precio),
                    stock: parseInt(formData.stock),
                    peso: parseFloat(formData.peso),
                    categoriaId: parseInt(formData.categoriaId)
                }),
            });

            if (response.ok) {
                alert(productId ? "Producto actualizado" : "Producto creado");
                onNavigate("products");
            } else {
                const error = await response.text();
                alert("Error: " + error);
            }
        } catch (error) {
            console.error("Error saving product:", error);
            alert("Error de conexión");
        }
    };

    return (
        <div className="p-8 bg-slate-950 min-h-screen text-slate-100">
            <div className="max-w-3xl mx-auto">
                <Button
                    variant="ghost"
                    onClick={() => onNavigate("products")}
                    className="mb-6 text-slate-400 hover:text-white"
                >
                    <ChevronLeft className="w-4 h-4 mr-2" />
                    Volver a Productos
                </Button>

                <Card className="bg-slate-900 border-slate-800 p-6">
                    <h2 className="text-2xl font-bold mb-6">
                        {productId ? "Editar Producto" : "Nuevo Producto"}
                    </h2>

                    <form onSubmit={handleSubmit} className="space-y-6">
                        <div className="space-y-2">
                            <Label>Nombre del Producto</Label>
                            <Input
                                value={formData.nombreProducto}
                                onChange={(e) => setFormData({ ...formData, nombreProducto: e.target.value })}
                                className="bg-slate-950 border-slate-800"
                                required
                            />
                        </div>

                        <div className="space-y-2">
                            <Label>Descripción</Label>
                            <Textarea
                                value={formData.descripcion}
                                onChange={(e: any) => setFormData({ ...formData, descripcion: e.target.value })}
                                required
                            />
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            <div className="space-y-2">
                                <Label>Precio (€)</Label>
                                <Input
                                    type="number"
                                    step="0.01"
                                    value={formData.precio}
                                    onChange={(e) => setFormData({ ...formData, precio: e.target.value })}
                                    className="bg-slate-950 border-slate-800"
                                    required
                                />
                            </div>
                            <div className="space-y-2">
                                <Label>Stock</Label>
                                <Input
                                    type="number"
                                    value={formData.stock}
                                    onChange={(e) => setFormData({ ...formData, stock: e.target.value })}
                                    className="bg-slate-950 border-slate-800"
                                    required
                                />
                            </div>
                        </div>

                        <div className="space-y-2">
                            <Label>URL de Imagen</Label>
                            <Input
                                value={formData.imagenPrincipal}
                                onChange={(e) => setFormData({ ...formData, imagenPrincipal: e.target.value })}
                                className="bg-slate-950 border-slate-800"
                                placeholder="https://..."
                            />
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            <div className="space-y-2">
                                <Label>Peso</Label>
                                <Input
                                    type="number"
                                    step="0.01"
                                    value={formData.peso}
                                    onChange={(e) => setFormData({ ...formData, peso: e.target.value })}
                                    className="bg-slate-950 border-slate-800"
                                    required
                                />
                            </div>
                            <div className="space-y-2">
                                <Label>Unidad</Label>
                                <Input
                                    value={formData.unidadMedida}
                                    onChange={(e) => setFormData({ ...formData, unidadMedida: e.target.value })}
                                    className="bg-slate-950 border-slate-800"
                                    placeholder="kg, g, l..."
                                    required
                                />
                            </div>
                        </div>

                        <Button type="submit" className="w-full bg-blue-600 hover:bg-blue-700">
                            {productId ? "Guardar Cambios" : "Crear Producto"}
                        </Button>
                    </form>
                </Card>
            </div>
        </div>
    );
}
