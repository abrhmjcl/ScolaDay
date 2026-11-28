<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

$c = new mysqli("localhost", "root", "", "scoladaydb");
if ($c->connect_errno) {
    $info = array(
        "result" => "ERROR",
        "message" => $c->connect_error
    );
    echo json_encode($info);
    die();
}
$c->set_charset("UTF8");

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $type = trim($_POST['type'] ?? '');
    $title = trim($_POST['title'] ?? '');
    $note = trim($_POST['note'] ?? '');
    $subject = trim($_POST['subject'] ?? '-');
    $category = trim($_POST['category'] ?? 'Morning');
    $dueDate = trim($_POST['due_date'] ?? '');
    $isMarked = (int) ($_POST['is_marked'] ?? 0);
    $isDone = (int) ($_POST['is_done'] ?? 0);
    $imageUrl = trim($_POST['image_url'] ?? '');

    if (empty($type) || empty($title)) {
        echo json_encode(array("result" => "ERROR", "message" => "type and title are required"));
        die();
    }

    $sql = "INSERT INTO notes (type, title, note, subject, category, due_date, is_marked, is_done, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ssssssiis", $type, $title, $note, $subject, $category, $dueDate, $isMarked, $isDone, $imageUrl);

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Note added successfully"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }

    $stmt->close();
} else {
    echo json_encode(array("result" => "ERROR", "message" => "POST method required"));
}

$c->close();
?>