<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try {
    $c = new mysqli("localhost", "root", "", "scoladaydb");
    $c->set_charset("UTF8");
} catch (Exception $e) {
    $info = array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['type']) && isset($_POST['title'])) {
    $type = trim($_POST['type']);
    $title = trim($_POST['title']);
    $note = isset($_POST['note']) ? trim($_POST['note']) : "";
    $subject = isset($_POST['subject']) ? trim($_POST['subject']) : "-";
    $category = isset($_POST['category']) ? trim($_POST['category']) : "Morning";
    $dueDate = isset($_POST['due_date']) ? trim($_POST['due_date']) : "";
    $isMarked = isset($_POST['is_marked']) ? (int) $_POST['is_marked'] : 0;
    $isDone = isset($_POST['is_done']) ? (int) $_POST['is_done'] : 0;
    $imageUrl = isset($_POST['image_url']) ? trim($_POST['image_url']) : "";

    if (empty($type) || empty($title)) {
        echo json_encode(array("result" => "ERROR", "message" => "type and title are required"));
        die();
    }

    $sql = "INSERT INTO notes (type, title, note, subject, category, due_date, is_marked, is_done, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ssssssiis", $type, $title, $note, $subject, $category, $dueDate, $isMarked, $isDone, $imageUrl);
    $stmt->execute();

    $info = array(
        "result" => "SUCCESS",
        "message" => "Note added successfully"
    );
    echo json_encode($info);
} else {
    $info = array(
        "result" => "ERROR",
        "message" => "Required parameters missing"
    );
    echo json_encode($info);
}
?>