const productList = document.getElementById("product-list");
const typeFilter = document.getElementById("type-filter");
const catalogStatus = document.getElementById("catalog-status");

let requestId = 0;

async function loadProducts() {
    const currentRequest = ++requestId;
    const typeId = typeFilter.value;

    let url = "/api/products";

    if (typeId !== "") {
        url += "?typeId=" + encodeURIComponent(typeId);
    }

    productList.replaceChildren();
    catalogStatus.textContent = "Loading products...";

    try {
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error("Failed to load products");
        }

        const products = await response.json();

        if (currentRequest !== requestId) {
            return;
        }

        displayProducts(products);

        catalogStatus.textContent = products.length === 0
            ? "No products found."
            : "";

    } catch (error) {
        if (currentRequest === requestId) {
            catalogStatus.textContent = "Unable to load products.";
        }

        console.error(error);
    }
}

function displayProducts(products) {
    productList.replaceChildren();

    products.forEach(product => {
        const card = document.createElement("article");

        const image = document.createElement("img");
        image.src = product.imagePath;
        image.alt = product.name;
        image.width = 200;

        const name = document.createElement("h2");
        name.textContent = product.name;

        const type = document.createElement("p");
        type.textContent = product.typeName;

        const price = document.createElement("p");
        price.textContent = product.price.toFixed(2) + " UAH";

        card.append(image, name, type, price);
        productList.appendChild(card);
    });
}

typeFilter.addEventListener("change", loadProducts);

loadProducts();