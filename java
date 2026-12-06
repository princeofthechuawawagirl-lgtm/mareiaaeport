
let activities = JSON.parse(
    localStorage.getItem("creativeActivities") || "[]"
);

let editingIndex = -1;

function openForm() {
    document.getElementById("formArea").hidden = false;
}

function closeForm() {
    document.getElementById("formArea").hidden = true;
    clearForm();
}

function clearForm() {
    document.getElementById("activityName").value = "";
    document.getElementById("activityType").value = "Quiz";
    document.getElementById("score").value = "";
    document.getElementById("totalScore").value = "";
    document.getElementById("picture").value = "";
    document.getElementById("date").value = "";
    document.getElementById("notes").value = "";
    editingIndex = -1;
}

function saveActivity() {
    let name = document.getElementById("activityName").value.trim();
    let type = document.getElementById("activityType").value;
    let scoreText = document.getElementById("score").value;
    let totalText = document.getElementById("totalScore").value;
    let date = document.getElementById("date").value;
    let notes = document.getElementById("notes").value;
    let picture = document.getElementById("picture").files[0];

    let error = document.getElementById("error");

    error.textContent = "";

    if (name === "") {
        error.textContent = "Please enter an activity name.";
        return;
    }

    if ((scoreText === "") !== (totalText === "")) {
        error.textContent = "Enter both score fields or leave both empty.";
        return;
    }

    let score = scoreText === "" ? null : Number(scoreText);
    let total = totalText === "" ? null : Number(totalText);

    if (score !== null &&
        (!Number.isFinite(score) ||
         !Number.isFinite(total) ||
         score < 0 || total <= 0 || score > total)) {
        error.textContent = "Please enter a valid score.";
        return;
    }

    if (picture && picture.size > 5 * 1024 * 1024) {
        error.textContent = "Image must be 5 MB or smaller.";
        return;
    }

    if (picture &&
        !["image/jpeg", "image/png", "image/webp"].includes(picture.type)) {
        error.textContent = "Please upload JPG, PNG, or WEBP.";
        return;
    }

    let oldImage = editingIndex >= 0
        ? activities[editingIndex].image : "";

    function finishSave(image) {
        let activity = {
            name: name,
            type: type,
            score: score,
            total: total,
            date: date,
            notes: notes,
            image: image
        };

        let previous = [...activities];

        if (editingIndex >= 0) {
            activities[editingIndex] = activity;
        } else {
            activities.push(activity);
        }

        try {
            localStorage.setItem(
                "creativeActivities",
                JSON.stringify(activities)
            );
        } catch (e) {
            activities = previous;
            error.textContent =
                "Storage is full. Try a smaller picture or remove old activities.";
            return;
        }

        closeForm();
        displayActivities();
    }

    if (picture) {
        let reader = new FileReader();

        reader.onload = function() {
            finishSave(reader.result);
        };

        reader.onerror = function() {
            error.textContent = "Could not read the picture.";
        };

        reader.readAsDataURL(picture);
    } else {
        finishSave(oldImage);
    }
}

function displayActivities() {
    let list = document.getElementById("activityList");

    list.innerHTML = "";

    let total = activities.length;
    let graded = 0;
    let average = 0;

    activities.forEach((activity, index) => {
        let percentage = activity.score !== null &&
                         activity.total > 0
            ? (activity.score / activity.total) * 100
            : null;

        if (percentage !== null) {
            graded++;
            average += percentage;
        }

        let card = document.createElement("div");
        card.className = "activity";

        let title = document.createElement("h3");
        title.textContent = activity.name;

        let category = document.createElement("p");
        category.textContent = activity.type;

        let date = document.createElement("p");
        date.textContent = activity.date || "No date entered";

        card.appendChild(title);
        card.appendChild(category);
        card.appendChild(date);

        if (activity.image) {
            let img = document.createElement("img");
            img.src = activity.image;
            img.alt = "Picture of " + activity.name;
            card.appendChild(img);
        }

        let scoreText = document.createElement("p");
        scoreText.className = "score-display";

        scoreText.textContent = percentage === null
            ? "Not graded"
            : activity.score + " / " + activity.total +
              " (" + percentage.toFixed(1) + "%)";

        card.appendChild(scoreText);

        let notes = document.createElement("p");
        notes.textContent = activity.notes || "";
        card.appendChild(notes);

        let editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.className = "edit";

        editButton.onclick = function() {
            editActivity(index);
        };

        let deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.className = "delete";

        deleteButton.onclick = function() {
            deleteActivity(index);
        };

        card.appendChild(editButton);
        card.appendChild(deleteButton);

        list.appendChild(card);
    });

    document.getElementById("total").textContent = total;
    document.getElementById("graded").textContent = graded;

    document.getElementById("average").textContent =
        graded > 0
        ? (average / graded).toFixed(1) + "%"
        : "0%";
}

function editActivity(index) {
    let activity = activities[index];

    editingIndex = index;

    document.getElementById("activityName").value = activity.name;
    document.getElementById("activityType").value = activity.type;
    document.getElementById("score").value = activity.score ?? "";
    document.getElementById("totalScore").value = activity.total ?? "";
    document.getElementById("date").value = activity.date;
    document.getElementById("notes").value = activity.notes;

    openForm();
}

function deleteActivity(index) {
    if (confirm("Are you sure you want to delete this activity?")) {
        let previous = [...activities];

        activities.splice(index, 1);

        try {
            localStorage.setItem(
                "creativeActivities",
                JSON.stringify(activities)
            );
        } catch (e) {
            activities = previous;
            alert("Could not save the changes.");
            return;
        }

        displayActivities();
    }
}

displayActivities();

