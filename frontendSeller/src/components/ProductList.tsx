import { useState, useEffect } from "react";
import { Button } from "./ui/button";
import { Card } from "./ui/card";
import { Plus, Edit, Trash2 } from "lucide-react";
import { API_URL } from "../config";

interface Product {
    productoId: number;
    nombreProducto: string;
    precio: number;
    stock: number;
    imagenPrincipal: string;
    nombreCategoria: string;
}

interface ProductListProps {
    onNavigate: (page: string, params?: any) => void;
}

export function ProductList({ onNavigate }: ProductListProps) {
    const [products, setProducts] = useState<Product[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchProducts();
    }, []);

    const fetchProducts = async () => {
        try {
            const token = localStorage.getItem("token");
            const response = await fetch(`${API_URL}/productos/vendedor`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            if (response.ok) {
                const data = await response.json();
                setProducts(data);
            } else {
                console.error("Failed to fetch products");
            }
        } catch (error) {
            console.error("Error fetching products:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (!confirm("¿Estás seguro de eliminar este producto?")) return;

        try {
            const token = localStorage.getItem("token");
            const response = await fetch(`${API_URL}/productos/${id}`, {
                method: "DELETE",
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (response.ok) {
                setProducts(products.filter((p) => p.productoId !== id));
            } else {
                alert("Error al eliminar producto");
            }
        } catch (error) {
            console.error("Error deleting product:", error);
        }
    };

    if (loading) return <div className="text-white">Cargando productos...</div>;

    return (
        <div className="p-8 bg-slate-950 min-h-screen text-slate-100">
            <div className="max-w-7xl mx-auto">
                <div className="flex justify-between items-center mb-8">
                    <h1 className="text-3xl font-bold">Mis Productos</h1>
                    <Button
                        onClick={() => onNavigate("product-form")}
                        className="bg-blue-600 hover:bg-blue-700"
                    >
                        <Plus className="w-4 h-4 mr-2" />
                        Nuevo Producto
                    </Button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {products.map((product) => (
                        <Card key={product.productoId} className="bg-slate-900 border-slate-800 overflow-hidden">
                            <div className="aspect-video relative">
                                <img
                                    src={product.imagenPrincipal || "https://via.placeholder.com/300"}
                                    alt={product.nombreProducto}
                                    className="w-full h-full object-cover"
                                />
                            </div>
                            <div className="p-4">
                                <h3 className="font-semibold text-lg mb-1">{product.nombreProducto}</h3>
                                <p className="text-slate-400 text-sm mb-4">{product.nombreCategoria}</p>
                                <div className="flex justify-between items-center mb-4">
                                    <span className="text-xl font-bold">€{product.precio}</span>
                                    <span className="text-sm text-slate-400">Stock: {product.stock}</span>
                                </div>
                                <div className="flex gap-2">
                                    <Button
                                        variant="outline"
                                        className="flex-1 border-slate-700 hover:bg-slate-800"
                                        onClick={() => onNavigate("product-form", { id: product.productoId })}
                                    >
                                        <Edit className="w-4 h-4 mr-2" />
                                        Editar
                                    </Button>
                                    <Button
                                        variant="destructive"
                                        size="icon"
                                        onClick={() => handleDelete(product.productoId)}
                                    >
                                        <Trash2 className="w-4 h-4" />
                                    </Button>
                                </div>
                            </div>
                        </Card>
                    ))}
                </div>
            </div>
        </div>
    );
}
